package com.james.vishka.transaction_api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public OpenAPI transactionApiOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Transaction API")
                        .description("""
                                REST API for storing transactions and retrieving them
                                with real-time currency conversion via the US Treasury Reporting
                                Rates of Exchange API.

                                **Key rules:**
                                - Transaction amounts must be submitted in USD
                                - Currency conversion uses the most recent Treasury exchange rate
                                  on or before the transaction date
                                - A valid exchange rate must exist within 6 months of the transaction date
                                """)
                        .version("1.0.0"))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("Local Development Server Only")
                ));
    }
}
