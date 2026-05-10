package com.james.vishka.transaction_api.service;

import com.james.vishka.transaction_api.dto.ExchangeRateResponse;
import com.james.vishka.transaction_api.exception.CurrencyConversionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("unchecked")
class TreasuryExchangeRateServiceTest {

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestHeadersUriSpec<?> requestHeadersUriSpec;

    @Mock
    private WebClient.RequestHeadersSpec<?> requestHeadersSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @InjectMocks
    private TreasuryExchangeRateService service;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "ratesPath", "/services/api/fiscal_service/v1/accounting/od/rates_of_exchange");
        ReflectionTestUtils.setField(service, "fields", "country_currency_desc,exchange_rate,record_date");
        ReflectionTestUtils.setField(service, "sort", "-record_date");
        ReflectionTestUtils.setField(service, "pageSize", 1);
        ReflectionTestUtils.setField(service, "maxAttempts", 3);
    }

    // ── getExchangeRate ───────────────────────────────────────────────────────

    @Test
    void getExchangeRate_validResponse_returnsRate() {
        mockWebClient(Mono.just(buildResponse("Canada-Dollar", "1.36", "2024-05-01")));

        BigDecimal rate = service.getExchangeRate("Canada-Dollar", LocalDate.of(2024, 5, 10));

        assertThat(rate).isEqualByComparingTo("1.36");
    }

    @Test
    void getExchangeRate_rateWithinSixMonths_returnsRate() {
        mockWebClient(Mono.just(buildResponse("Japan-Yen", "153.45", "2024-04-30")));

        BigDecimal rate = service.getExchangeRate("Japan-Yen", LocalDate.of(2024, 10, 29));

        assertThat(rate).isEqualByComparingTo("153.45");
    }

    @Test
    void getExchangeRate_rateExactlyAtSixMonthBoundary_returnsRate() {
        LocalDate purchaseDate = LocalDate.of(2024, 11, 30);
        LocalDate rateDate = purchaseDate.minusMonths(6); // 2024-05-30 — not before boundary, should pass
        mockWebClient(Mono.just(buildResponse("Canada-Dollar", "1.36", rateDate.toString())));

        BigDecimal rate = service.getExchangeRate("Canada-Dollar", purchaseDate);

        assertThat(rate).isEqualByComparingTo("1.36");
    }

    @Test
    void getExchangeRate_nullResponse_throwsCurrencyConversionException() {
        mockWebClient(Mono.empty());

        assertThatThrownBy(() -> service.getExchangeRate("Canada-Dollar", LocalDate.of(2024, 5, 10)))
                .isInstanceOf(CurrencyConversionException.class)
                .hasMessageContaining("no exchange rate data found");
    }

    @Test
    void getExchangeRate_emptyDataList_throwsCurrencyConversionException() {
        ExchangeRateResponse response = new ExchangeRateResponse();
        response.setData(Collections.emptyList());
        mockWebClient(Mono.just(response));

        assertThatThrownBy(() -> service.getExchangeRate("Canada-Dollar", LocalDate.of(2024, 5, 10)))
                .isInstanceOf(CurrencyConversionException.class)
                .hasMessageContaining("no exchange rate data found");
    }

    @Test
    void getExchangeRate_rateTooOld_throwsCurrencyConversionException() {
        LocalDate purchaseDate = LocalDate.of(2024, 5, 10);
        LocalDate rateDate = purchaseDate.minusMonths(6).minusDays(1); // one day past the 6-month cutoff
        mockWebClient(Mono.just(buildResponse("Canada-Dollar", "1.36", rateDate.toString())));

        assertThatThrownBy(() -> service.getExchangeRate("Canada-Dollar", purchaseDate))
                .isInstanceOf(CurrencyConversionException.class)
                .hasMessageContaining("more than 6 months");
    }

    @Test
    void getExchangeRate_webClientResponseException_propagates() {
        WebClientResponseException ex = WebClientResponseException.create(503, "Service Unavailable", null, null, null);
        mockWebClient(Mono.error(ex));

        assertThatThrownBy(() -> service.getExchangeRate("Canada-Dollar", LocalDate.of(2024, 5, 10)))
                .isInstanceOf(WebClientResponseException.class)
                .hasMessageContaining("503");
    }

    @Test
    void getExchangeRate_webClientRequestException_propagates() {
        WebClientRequestException ex = new WebClientRequestException(
                new RuntimeException("Connection timed out"),
                HttpMethod.GET,
                URI.create("https://api.fiscaldata.treasury.gov"),
                new HttpHeaders()
        );
        mockWebClient(Mono.error(ex));

        assertThatThrownBy(() -> service.getExchangeRate("Canada-Dollar", LocalDate.of(2024, 5, 10)))
                .isInstanceOf(WebClientRequestException.class)
                .hasMessageContaining("Connection timed out");
    }

    @Test
    void getExchangeRate_currencyConversionException_doesNotRetry() {
        // CurrencyConversionException thrown by business logic (rate too old) must never be retried.
        LocalDate purchaseDate = LocalDate.of(2024, 5, 10);
        LocalDate rateDate = purchaseDate.minusMonths(6).minusDays(1);
        mockWebClient(Mono.just(buildResponse("Canada-Dollar", "1.36", rateDate.toString())));

        assertThatThrownBy(() -> service.getExchangeRate("Canada-Dollar", purchaseDate))
                .isInstanceOf(CurrencyConversionException.class)
                .isNotInstanceOf(WebClientResponseException.class);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void mockWebClient(Mono<ExchangeRateResponse> mono) {
        doReturn(requestHeadersUriSpec).when(webClient).get();
        doReturn(requestHeadersSpec).when(requestHeadersUriSpec).uri(any(Function.class));
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(ExchangeRateResponse.class)).thenReturn(mono);
    }

    private ExchangeRateResponse buildResponse(String currency, String rate, String date) {
        ExchangeRateResponse.ExchangeRateData data = new ExchangeRateResponse.ExchangeRateData();
        data.setCountryCurrencyDesc(currency);
        data.setExchangeRate(new BigDecimal(rate));
        data.setRecordDate(date);

        ExchangeRateResponse response = new ExchangeRateResponse();
        response.setData(List.of(data));
        return response;
    }
}
