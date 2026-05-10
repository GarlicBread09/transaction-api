package com.james.vishka.transaction_api.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;

import javax.net.ssl.SSLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class WebClientConfigTest {

    private WebClientConfig webClientConfig;

    @BeforeEach
    void setUp() {
        webClientConfig = new WebClientConfig();
        ReflectionTestUtils.setField(webClientConfig, "baseUrl", "https://api.fiscaldata.treasury.gov");
    }

    @Test
    void webClient_createsBean_withoutThrowing() {
        assertThatCode(() -> webClientConfig.webClient())
                .doesNotThrowAnyException();
    }

    @Test
    void webClient_returnsNonNullInstance() throws SSLException {
        WebClient webClient = webClientConfig.webClient();

        assertThat(webClient).isNotNull();
    }

    @Test
    void webClient_eachCall_returnsNewInstance() throws SSLException {
        WebClient first = webClientConfig.webClient();
        WebClient second = webClientConfig.webClient();

        assertThat(first).isNotSameAs(second);
    }
}
