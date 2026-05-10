package com.james.vishka.transaction_api.config;

import io.swagger.v3.oas.models.OpenAPI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class OpenApiConfigTest {

    private OpenApiConfig openApiConfig;

    @BeforeEach
    void setUp() {
        openApiConfig = new OpenApiConfig();
        ReflectionTestUtils.setField(openApiConfig, "serverPort", "8080");
    }

    @Test
    void transactionApiOpenAPI_returnsNonNullBean() {
        assertThat(openApiConfig.transactionApiOpenAPI()).isNotNull();
    }

    @Test
    void transactionApiOpenAPI_hasCorrectTitle() {
        OpenAPI openAPI = openApiConfig.transactionApiOpenAPI();

        assertThat(openAPI.getInfo().getTitle()).isEqualTo("Transaction API");
    }

    @Test
    void transactionApiOpenAPI_hasCorrectVersion() {
        OpenAPI openAPI = openApiConfig.transactionApiOpenAPI();

        assertThat(openAPI.getInfo().getVersion()).isEqualTo("1.0.0");
    }

    @Test
    void transactionApiOpenAPI_hasNonBlankDescription() {
        OpenAPI openAPI = openApiConfig.transactionApiOpenAPI();

        assertThat(openAPI.getInfo().getDescription()).isNotBlank();
    }

    @Test
    void transactionApiOpenAPI_hasOneServer() {
        OpenAPI openAPI = openApiConfig.transactionApiOpenAPI();

        assertThat(openAPI.getServers()).hasSize(1);
    }

    @Test
    void transactionApiOpenAPI_serverUrlContainsConfiguredPort() {
        OpenAPI openAPI = openApiConfig.transactionApiOpenAPI();

        assertThat(openAPI.getServers().get(0).getUrl()).contains("8080");
    }
}
