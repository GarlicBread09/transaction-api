package com.james.vishka.transaction_api.service;

import com.james.vishka.transaction_api.config.AppConstants;
import com.james.vishka.transaction_api.dto.ExchangeRateResponse;
import com.james.vishka.transaction_api.exception.CurrencyConversionException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.retry.RetryContext;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.retry.support.RetrySynchronizationManager;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TreasuryExchangeRateService {

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final WebClient webClient;

    @Value("${treasury.api.rates-path}")
    private String ratesPath;

    @Value("${treasury.api.fields}")
    private String fields;

    @Value("${treasury.api.sort}")
    private String sort;

    @Value("${treasury.api.page-size}")
    private int pageSize;

    @Value("${treasury.api.retry.max-attempts}")
    private int maxAttempts;

    @Retryable(
            retryFor = {WebClientResponseException.class, WebClientRequestException.class},
            noRetryFor = CurrencyConversionException.class,
            maxAttemptsExpression = "${treasury.api.retry.max-attempts}",
            backoff = @Backoff(delayExpression = "#{${treasury.api.retry.wait-seconds} * 1000}"),
            listeners = "treasuryRetryListener"
    )
    public BigDecimal getExchangeRate(String currency, LocalDate purchaseDate) {
        int currentAttempt = Optional.ofNullable(RetrySynchronizationManager.getContext())
                .map(RetryContext::getRetryCount)
                .orElse(0) + 1;
        log.info(AppConstants.LOG_EXCHANGE_RATE_ATTEMPT, currency, purchaseDate, currentAttempt, maxAttempts);

        String filterParam = String.format(
                "country_currency_desc:eq:%s,record_date:lte:%s",
                currency,
                purchaseDate.format(DATE_FMT)
        );

        ExchangeRateResponse response = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(ratesPath)
                        .queryParam("fields", fields)
                        .queryParam("filter", filterParam)
                        .queryParam("sort", sort)
                        .queryParam("page[size]", pageSize)
                        .build())
                .retrieve()
                .bodyToMono(ExchangeRateResponse.class)
                .block();

        if (response == null || response.getData() == null || response.getData().isEmpty()) {
            throw new CurrencyConversionException(
                    String.format(AppConstants.ERR_NO_EXCHANGE_RATE_DATA, currency));
        }

        List<ExchangeRateResponse.ExchangeRateData> data = response.getData();
        ExchangeRateResponse.ExchangeRateData rateEntry = data.get(0);

        LocalDate rateDate = LocalDate.parse(rateEntry.getRecordDate(), DATE_FMT);
        LocalDate sixMonthsBeforePurchase = purchaseDate.minusMonths(6);

        if (rateDate.isBefore(sixMonthsBeforePurchase)) {
            log.warn(AppConstants.LOG_EXCHANGE_RATE_RATE_TOO_OLD, currency, rateDate, purchaseDate);
            throw new CurrencyConversionException(
                    String.format(AppConstants.ERR_EXCHANGE_RATE_TOO_OLD, currency, rateDate, purchaseDate));
        }

        log.info(AppConstants.LOG_EXCHANGE_RATE_SUCCESS, rateEntry.getExchangeRate(), currency, rateEntry.getRecordDate());
        return rateEntry.getExchangeRate();
    }

    @Recover
    public BigDecimal recoverGetExchangeRate(WebClientException ex, String currency, LocalDate purchaseDate) {
        log.error(AppConstants.LOG_EXCHANGE_RATE_EXHAUSTED, maxAttempts, currency, purchaseDate);
        throw new CurrencyConversionException(
                String.format(AppConstants.ERR_EXCHANGE_RATE_API_FAILURE, maxAttempts, ex.getMessage()));
    }

    @Recover
    public BigDecimal recoverGetExchangeRate(CurrencyConversionException ex, String currency, LocalDate purchaseDate) {
        throw ex;
    }
}
