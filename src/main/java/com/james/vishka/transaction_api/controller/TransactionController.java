package com.james.vishka.transaction_api.controller;

import com.james.vishka.transaction_api.dto.TransactionRequest;
import com.james.vishka.transaction_api.dto.TransactionResponse;
import com.james.vishka.transaction_api.model.SupportedCurrency;
import com.james.vishka.transaction_api.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/transaction")
@RequiredArgsConstructor
@Tag(name = "Transactions", description = "Operations for storing and retrieving transaction related details ")
public class TransactionController {

    private final TransactionService transactionService;

    @Operation(
            summary = "Store a new transaction",
            description = """
            Creates and persists a new purchase transaction.

            **Rules:**
            - `amount` must be a positive value in USD with no more than 2 decimal places
            - `description` must not exceed 50 characters
            - `transactionDate` must not be in the future
            - `currency` must be `USD` (only USD is accepted at store time)

            A unique UUID is automatically assigned and returned in the response.
            """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Transaction stored successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = TransactionResponse.class),
                            examples = @ExampleObject(value = """
                    {
                      "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
                      "description": "Hotel stay",
                      "transactionDate": "2024-05-10",
                      "originalCurrency": "USD",
                      "originalAmount": 200.50
                    }
                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "One or more request fields failed validation — check the `details` map for per-field messages",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            examples = @ExampleObject(value = """
                    {
                      "timestamp": "2024-05-10T12:00:00",
                      "status": 400,
                      "error": "Validation failed",
                      "details": {
                        "description": "Description must not exceed 50 characters",
                        "amount": "Transaction amount must be greater than zero",
                        "transactionDate": "Transaction date cannot be in the future"
                      }
                    }
                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected server error",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            examples = @ExampleObject(value = """
                    {
                      "timestamp": "2024-05-10T12:00:00",
                      "status": 500,
                      "error": "An unexpected error occurred"
                    }
                    """)
                    )
            )
    })
    @PostMapping
    public ResponseEntity<TransactionResponse> createTransaction(@io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Purchase transaction details. Amount must be in USD.",
            required = true,
            content = @Content(
                    schema = @Schema(implementation = TransactionRequest.class),
                    examples = @ExampleObject(value = """
                        {
                          "description": "Hotel stay",
                          "transactionDate": "2024-05-10",
                          "amount": 200.50,
                          "currency": "USD"
                        }
                        """)
            )
    ) @Valid @RequestBody TransactionRequest transactionRequest) {
        TransactionResponse response = transactionService.saveTransaction(transactionRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @Operation(
            summary = "Retrieve a transaction with currency conversion",
            description = """
            Retrieves a stored purchase transaction by its UUID and converts the original USD amount
            to the specified target currency using the US Treasury Reporting Rates of Exchange API.

            **Exchange rate rules:**
            - The rate used is the most recent rate recorded **on or before** the transaction date
            - A valid rate must exist within **6 months** of the transaction date — otherwise a 422 is returned

            **`currency` parameter:**
            Must be a valid Treasury API `country_currency_desc` value, for example:
            `Canada-Dollar`, `Euro Zone-Euro`, `Japan-Yen`, `United Kingdom-Pound`.

            Full list of accepted values: see the `SupportedCurrency` enum or the
            [Treasury Rates of Exchange API](https://api.fiscaldata.treasury.gov/services/api/fiscal_service/v1/accounting/od/rates_of_exchange).
            """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Transaction retrieved and converted successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = TransactionResponse.class),
                            examples = @ExampleObject(value = """
                    {
                      "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
                      "description": "Hotel stay",
                      "transactionDate": "2024-05-10",
                      "originalCurrency": "USD",
                      "originalAmount": 200.50,
                      "targetCurrency": "Canada-Dollar",
                      "exchangeRate": 1.36,
                      "convertedAmount": 272.68
                    }
                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request — either the `currency` value is not a recognised Treasury descriptor, the `currency` param is missing, or the `id` is not a valid UUID",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            examples = {
                                    @ExampleObject(name = "Invalid currency", value = """
                    {
                      "timestamp": "2024-05-10T12:00:00",
                      "status": 400,
                      "error": "'Fake-Currency' is not a supported currency. Value must match a Treasury Reporting Rates of Exchange descriptor e.g. 'Canada-Dollar', 'Japan-Yen', 'Euro Zone-Euro'."
                    }
                    """),
                                    @ExampleObject(name = "Missing currency param", value = """
                    {
                      "timestamp": "2024-05-10T12:00:00",
                      "status": 400,
                      "error": "Required parameter 'currency' is missing"
                    }
                    """),
                                    @ExampleObject(name = "Invalid UUID", value = """
                    {
                      "timestamp": "2024-05-10T12:00:00",
                      "status": 400,
                      "error": "'not-a-uuid' is not a valid UUID"
                    }
                    """)
                            }
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No transaction found for the given ID",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            examples = @ExampleObject(value = """
                    {
                      "timestamp": "2024-05-10T12:00:00",
                      "status": 404,
                      "error": "Transaction not found with id: 3fa85f64-5717-4562-b3fc-2c963f66afa6"
                    }
                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "422",
                    description = "No exchange rate available within 6 months of the transaction date",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            examples = @ExampleObject(value = """
                    {
                      "timestamp": "2024-05-10T12:00:00",
                      "status": 422,
                      "error": "The purchase cannot be converted to the target currency 'Canada-Dollar': the closest available exchange rate (2023-11-30) is more than 6 months before the purchase date (2024-06-15)."
                    }
                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected server error",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            examples = @ExampleObject(value = """
                    {
                      "timestamp": "2024-05-10T12:00:00",
                      "status": 500,
                      "error": "An unexpected error occurred"
                    }
                    """)
                    )
            )
    })
    @GetMapping(value = "/{id}")
    public ResponseEntity<TransactionResponse> retrieveTransaction(@Parameter(description = "Unique identifier of the transaction", required = true,
                                                                               example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
                                                                       @PathVariable UUID id,
                                                                   @Parameter(
                                                                           description = "Target currency as a Treasury API `country_currency_desc` value. Case-insensitive.",
                                                                           required = true,
                                                                           example = "Canada-Dollar",
                                                                           schema = @Schema(implementation = SupportedCurrency.class)
                                                                   ) @RequestParam("currency") String currency) {

        SupportedCurrency supportedCurrency = SupportedCurrency.fromTreasuryValue(currency);

        TransactionResponse response = transactionService.getTransactionDetails(id, supportedCurrency);
        return ResponseEntity.ok(response);

    }


}
