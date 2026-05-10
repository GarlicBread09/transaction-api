package com.james.vishka.transaction_api.service;

import com.james.vishka.transaction_api.dto.ExchangeRateResponse;
import com.james.vishka.transaction_api.exception.CurrencyConversionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest(properties = "treasury.api.retry.wait-seconds=0")
@SuppressWarnings("unchecked")
class TreasuryExchangeRateServiceRetryIntegrationTest {

    @Autowired
    private TreasuryExchangeRateService service;

    @MockitoBean
    private WebClient webClient;

    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;
    private WebClient.RequestHeadersSpec requestHeadersSpec;
    private WebClient.ResponseSpec responseSpec;

    @BeforeEach
    void setUp() {
        requestHeadersUriSpec = mock(WebClient.RequestHeadersUriSpec.class);
        requestHeadersSpec = mock(WebClient.RequestHeadersSpec.class);
        responseSpec = mock(WebClient.ResponseSpec.class);
    }

    // ── retry on transient errors ─────────────────────────────────────────────

    @Test
    void getExchangeRate_webClientResponseException_retriesAndExhaustsToRecover() {
        WebClientResponseException ex = WebClientResponseException.create(503, "Service Unavailable", null, null, null);
        mockWebClientToThrow(Mono.error(ex));

        assertThatThrownBy(() -> service.getExchangeRate("Canada-Dollar", LocalDate.of(2024, 5, 10)))
                .isInstanceOf(CurrencyConversionException.class)
                .hasMessageContaining("after 3 attempts")
                .hasMessageContaining("503");

        verify(webClient, times(3)).get();
    }

    @Test
    void getExchangeRate_webClientRequestException_retriesAndExhaustsToRecover() {
        WebClientRequestException ex = new WebClientRequestException(
                new RuntimeException("Connection timed out"),
                HttpMethod.GET,
                URI.create("https://api.fiscaldata.treasury.gov"),
                new HttpHeaders()
        );
        mockWebClientToThrow(Mono.error(ex));

        assertThatThrownBy(() -> service.getExchangeRate("Canada-Dollar", LocalDate.of(2024, 5, 10)))
                .isInstanceOf(CurrencyConversionException.class)
                .hasMessageContaining("after 3 attempts");

        verify(webClient, times(3)).get();
    }

    // ── no retry on business logic exceptions ────────────────────────────────

    @Test
    void getExchangeRate_rateTooOld_doesNotRetry() {
        LocalDate purchaseDate = LocalDate.of(2024, 5, 10);
        LocalDate tooOldDate = purchaseDate.minusMonths(6).minusDays(1);
        mockWebClientToThrow(Mono.just(buildResponse("Canada-Dollar", "1.36", tooOldDate.toString())));

        assertThatThrownBy(() -> service.getExchangeRate("Canada-Dollar", purchaseDate))
                .isInstanceOf(CurrencyConversionException.class)
                .hasMessageContaining("more than 6 months");

        verify(webClient, times(1)).get();
    }

    @Test
    void getExchangeRate_emptyResponse_doesNotRetry() {
        ExchangeRateResponse empty = new ExchangeRateResponse();
        empty.setData(List.of());
        mockWebClientToThrow(Mono.just(empty));

        assertThatThrownBy(() -> service.getExchangeRate("Canada-Dollar", LocalDate.of(2024, 5, 10)))
                .isInstanceOf(CurrencyConversionException.class)
                .hasMessageContaining("no exchange rate data found");

        verify(webClient, times(1)).get();
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private void mockWebClientToThrow(Mono<?> mono) {
        doReturn(requestHeadersUriSpec).when(webClient).get();
        doReturn(requestHeadersSpec).when(requestHeadersUriSpec).uri(any(Function.class));
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(ExchangeRateResponse.class)).thenReturn((Mono<ExchangeRateResponse>) mono);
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
