package com.james.vishka.transaction_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class TransactionRequest {

    @Schema(description = "Purchase amount in USD. Must be positive with no more than 2 decimal places.", example = "200.50")
    @NotNull(message = "Transaction amount is required")
    @DecimalMin(value = "0.01", message = "Transaction amount must be greater than zero")
    @Digits(integer = 15, fraction = 2, message = "Amount must have no more than 2 decimal places")
    private BigDecimal amount;

    @Schema(description = "Currency of the purchase amount. Must be 'USD' — only USD is accepted at store time.", example = "USD")
    @NotNull(message = "Currency is required")
    @Pattern(
            regexp = "^[Uu][Ss][Dd]$",
            message = "Transaction amount must be submitted in USD (United States Dollars)"
    )
    private String currency = "USD";

    @Schema(description = "Brief description of the purchase. Max 50 characters.", example = "Hotel stay")
    @NotBlank(message = "Description must not be blank")
    @Size(max = 50, message = "Description must not exceed 50 characters")
    private String description;

    @Schema(description = "Date the purchase was made in YYYY-MM-DD format. Cannot be in the future.", example = "2024-05-10")
    @NotNull(message = "Transaction date is required")
    @PastOrPresent(message = "Transaction date cannot be in the future")
    private LocalDate transactionDate;
}
