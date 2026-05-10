package com.james.vishka.transaction_api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.james.vishka.transaction_api.dto.TransactionRequest;
import com.james.vishka.transaction_api.dto.TransactionResponse;
import com.james.vishka.transaction_api.exception.CurrencyConversionException;
import com.james.vishka.transaction_api.exception.TransactionNotFoundException;
import com.james.vishka.transaction_api.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransactionService transactionService;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    // ── POST /transaction ─────────────────────────────────────────────────────

    @Test
    void createTransaction_validRequest_returns201() throws Exception {
        UUID id = UUID.randomUUID();
        TransactionResponse response = new TransactionResponse(
                id, "Hotel stay", LocalDate.of(2024, 5, 10), new BigDecimal("200.50"));

        when(transactionService.saveTransaction(any())).thenReturn(response);

        mockMvc.perform(post("/transaction")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildRequest("Hotel stay", LocalDate.of(2024, 5, 10), new BigDecimal("200.50"), "USD"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.description").value("Hotel stay"))
                .andExpect(jsonPath("$.transactionDate").value("2024-05-10"))
                .andExpect(jsonPath("$.originalCurrency").value("USD"))
                .andExpect(jsonPath("$.originalAmount").value(200.50));
    }

    @Test
    void createTransaction_blankDescription_returns400() throws Exception {
        mockMvc.perform(post("/transaction")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildRequest("", LocalDate.of(2024, 5, 10), new BigDecimal("200.50"), "USD"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation failed"))
                .andExpect(jsonPath("$.details.description").exists());
    }

    @Test
    void createTransaction_descriptionTooLong_returns400() throws Exception {
        mockMvc.perform(post("/transaction")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildRequest("A".repeat(51), LocalDate.of(2024, 5, 10), new BigDecimal("200.50"), "USD"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.description").value("Description must not exceed 50 characters"));
    }

    @Test
    void createTransaction_nullAmount_returns400() throws Exception {
        mockMvc.perform(post("/transaction")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildRequest("Hotel stay", LocalDate.of(2024, 5, 10), null, "USD"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.amount").value("Transaction amount is required"));
    }

    @Test
    void createTransaction_amountBelowMinimum_returns400() throws Exception {
        mockMvc.perform(post("/transaction")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildRequest("Hotel stay", LocalDate.of(2024, 5, 10), new BigDecimal("0.00"), "USD"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.amount").value("Transaction amount must be greater than zero"));
    }

    @Test
    void createTransaction_nullTransactionDate_returns400() throws Exception {
        mockMvc.perform(post("/transaction")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildRequest("Hotel stay", null, new BigDecimal("200.50"), "USD"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.transactionDate").value("Transaction date is required"));
    }

    @Test
    void createTransaction_futureDate_returns400() throws Exception {
        mockMvc.perform(post("/transaction")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildRequest("Hotel stay", LocalDate.now().plusDays(1), new BigDecimal("200.50"), "USD"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.transactionDate").value("Transaction date cannot be in the future"));
    }

    @Test
    void createTransaction_nonUsdCurrency_returns400() throws Exception {
        mockMvc.perform(post("/transaction")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildRequest("Hotel stay", LocalDate.of(2024, 5, 10), new BigDecimal("200.50"), "EUR"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.currency").value("Transaction amount must be submitted in USD (United States Dollars)"));
    }

    @Test
    void createTransaction_invalidDateFormat_returns400() throws Exception {
        String badDateJson = """
                {
                  "description": "Hotel stay",
                  "transactionDate": "10-05-2024",
                  "amount": 200.50,
                  "currency": "USD"
                }
                """;

        mockMvc.perform(post("/transaction")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badDateJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid date format for 'transactionDate'. Use YYYY-MM-DD e.g. 2026-04-08"));
    }

    @Test
    void createTransaction_malformedJson_returns400() throws Exception {
        mockMvc.perform(post("/transaction")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid-json}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid request format."));
    }

    @Test
    void createTransaction_amountTooManyDecimalPlaces_returns400() throws Exception {
        mockMvc.perform(post("/transaction")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildRequest("Hotel stay", LocalDate.of(2024, 5, 10), new BigDecimal("200.501"), "USD"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.amount").value("Amount must have no more than 2 decimal places"));
    }

    @Test
    void createTransaction_negativeAmount_returns400() throws Exception {
        mockMvc.perform(post("/transaction")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildRequest("Hotel stay", LocalDate.of(2024, 5, 10), new BigDecimal("-1.00"), "USD"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.amount").value("Transaction amount must be greater than zero"));
    }

    @Test
    void createTransaction_nullCurrency_returns400() throws Exception {
        mockMvc.perform(post("/transaction")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildRequest("Hotel stay", LocalDate.of(2024, 5, 10), new BigDecimal("200.50"), null))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.currency").value("Currency is required"));
    }

    // ── GET /transaction/{id} ─────────────────────────────────────────────────

    @Test
    void retrieveTransaction_validIdAndCurrency_returns200() throws Exception {
        UUID id = UUID.randomUUID();
        TransactionResponse response = new TransactionResponse(
                id, "Hotel stay", LocalDate.of(2024, 5, 10),
                new BigDecimal("200.50"), "Canada-Dollar",
                new BigDecimal("1.36"), new BigDecimal("272.68"));

        when(transactionService.getTransactionDetails(any(UUID.class), any())).thenReturn(response);

        mockMvc.perform(get("/transaction/{id}", id)
                        .param("currency", "Canada-Dollar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.originalCurrency").value("USD"))
                .andExpect(jsonPath("$.originalAmount").value(200.50))
                .andExpect(jsonPath("$.targetCurrency").value("Canada-Dollar"))
                .andExpect(jsonPath("$.exchangeRate").value(1.36))
                .andExpect(jsonPath("$.convertedAmount").value(272.68));
    }

    @Test
    void retrieveTransaction_invalidCurrency_returns400() throws Exception {
        mockMvc.perform(get("/transaction/{id}", UUID.randomUUID())
                        .param("currency", "Fake-Currency"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(containsString("is not a supported currency")));
    }

    @Test
    void retrieveTransaction_missingCurrencyParam_returns400() throws Exception {
        mockMvc.perform(get("/transaction/{id}", UUID.randomUUID()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Required parameter 'currency' is missing"));
    }

    @Test
    void retrieveTransaction_invalidUuid_returns400() throws Exception {
        mockMvc.perform(get("/transaction/{id}", "not-a-uuid")
                        .param("currency", "Canada-Dollar"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("'not-a-uuid' is not a valid UUID"));
    }

    @Test
    void retrieveTransaction_transactionNotFound_returns404() throws Exception {
        UUID id = UUID.randomUUID();

        when(transactionService.getTransactionDetails(any(UUID.class), any()))
                .thenThrow(new TransactionNotFoundException(id.toString()));

        mockMvc.perform(get("/transaction/{id}", id)
                        .param("currency", "Canada-Dollar"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value(containsString("Transaction not found")));
    }

    @Test
    void retrieveTransaction_noExchangeRateFound_returns422() throws Exception {
        when(transactionService.getTransactionDetails(any(UUID.class), any()))
                .thenThrow(new CurrencyConversionException(
                        "The purchase cannot be converted to the target currency 'Canada-Dollar': no exchange rate data found."));

        mockMvc.perform(get("/transaction/{id}", UUID.randomUUID())
                        .param("currency", "Canada-Dollar"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error").value(containsString("no exchange rate data found")));
    }

    @Test
    void retrieveTransaction_exchangeRateTooOld_returns422() throws Exception {
        when(transactionService.getTransactionDetails(any(UUID.class), any()))
                .thenThrow(new CurrencyConversionException(
                        "The purchase cannot be converted to the target currency 'Canada-Dollar': " +
                        "the closest available exchange rate (2023-11-30) is more than 6 months before the purchase date (2024-06-15)."));

        mockMvc.perform(get("/transaction/{id}", UUID.randomUUID())
                        .param("currency", "Canada-Dollar"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error").value(containsString("more than 6 months")));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private TransactionRequest buildRequest(String description, LocalDate date, BigDecimal amount, String currency) {
        TransactionRequest request = new TransactionRequest();
        request.setDescription(description);
        request.setTransactionDate(date);
        request.setAmount(amount);
        request.setCurrency(currency);
        return request;
    }
}
