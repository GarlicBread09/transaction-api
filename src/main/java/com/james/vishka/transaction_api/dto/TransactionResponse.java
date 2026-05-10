package com.james.vishka.transaction_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
public class TransactionResponse {

    @Schema(description = "Unique identifier assigned to the transaction.", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private final UUID id;

    @Schema(description = "Description of the purchase.", example = "Hotel stay")
    private final String description;

    @Schema(description = "Date the purchase was made.", example = "2024-05-10")
    private final LocalDate transactionDate;

    @Schema(description = "Currency of the original transaction amount. Always USD.", example = "USD")
    private final String originalCurrency;

    @Schema(description = "Original transaction amount in USD.", example = "200.50")
    private final BigDecimal originalAmount;

    @Schema(description = "Target currency used for conversion, as a Treasury API country_currency_desc value. Null on store response.", example = "Canada-Dollar")
    private final String targetCurrency;

    @Schema(description = "Exchange rate retrieved from the US Treasury Reporting Rates of Exchange API. Null on store response.", example = "1.36")
    private final BigDecimal exchangeRate;

    @Schema(description = "Original amount converted to the target currency, rounded to 2 decimal places. Null on store response.", example = "272.68")
    private final BigDecimal convertedAmount;


    // Constructor for store response (no conversion fields)
    public TransactionResponse(UUID id, String description,
                            LocalDate transactionDate, BigDecimal originalAmount) {
        this.id = id;
        this.description = description;
        this.transactionDate = transactionDate;
        this.originalCurrency = "USD";
        this.originalAmount = originalAmount;
        this.targetCurrency = null;
        this.exchangeRate = null;
        this.convertedAmount = null;
    }

    // Constructor for retrieve response (with conversion)
    public TransactionResponse(UUID id, String description, LocalDate transactionDate,
                            BigDecimal originalAmount, String targetCurrency,
                            BigDecimal exchangeRate, BigDecimal convertedAmount) {
        this.id = id;
        this.description = description;
        this.transactionDate = transactionDate;
        this.originalCurrency = "USD";
        this.originalAmount = originalAmount;
        this.targetCurrency = targetCurrency;
        this.exchangeRate = exchangeRate;
        this.convertedAmount = convertedAmount;
    }
}
