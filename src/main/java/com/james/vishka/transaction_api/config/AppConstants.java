package com.james.vishka.transaction_api.config;

public final class AppConstants {

    // ── ExchangeRateService ───────────────────────────────────────────────────
    public static final String LOG_EXCHANGE_RATE_ATTEMPT =
            "Fetching exchange rate for currency '{}' with purchase date '{}' (attempt {}/{})";
    public static final String LOG_EXCHANGE_RATE_SUCCESS =
            "Successfully retrieved exchange rate {} for currency '{}' on record date '{}'";
    public static final String LOG_EXCHANGE_RATE_RETRY =
            "Exchange rate API call failed (attempt {}/{}), retrying in {} second(s). Error: {}";
    public static final String LOG_EXCHANGE_RATE_EXHAUSTED =
            "All {} retry attempts exhausted for currency '{}' with purchase date '{}'";
    public static final String LOG_EXCHANGE_RATE_RATE_TOO_OLD =
            "Exchange rate for '{}' found on '{}' is outside the 6-month window for purchase date '{}'";

    public static final String ERR_EXCHANGE_RATE_API_FAILURE =
            "Failed to retrieve exchange rates from Treasury API after %d attempts: %s";
    public static final String ERR_NO_EXCHANGE_RATE_DATA =
            "The purchase cannot be converted to the target currency '%s': no exchange rate data found.";
    public static final String ERR_EXCHANGE_RATE_TOO_OLD =
            "The purchase cannot be converted to the target currency '%s': " +
                    "the closest available exchange rate (%s) is more than 6 months before the purchase date (%s).";

    // ── PurchaseService ───────────────────────────────────────────────────────
    public static final String LOG_PURCHASE_SAVING =
            "Saving new purchase: description='{}', date='{}', amount='{}'";
    public static final String LOG_PURCHASE_SAVED =
            "Purchase saved successfully with id='{}'";
    public static final String LOG_PURCHASE_FETCHING =
            "Fetching purchase id='{}' with currency conversion to '{}'";
    public static final String LOG_PURCHASE_CONVERTED =
            "Purchase id='{}' converted: originalAmount={} USD -> {} {} at rate {}";

    public static final String ERR_PURCHASE_NOT_FOUND =
            "Transaction not found with id: %s";

    // ── GlobalExceptionHandler ────────────────────────────────────────────────
    public static final String LOG_UNEXPECTED_ERROR =
            "Unexpected error occurred";
    public static final String ERR_UNEXPECTED =
            "An unexpected error occurred";
    public static final String ERR_VALIDATION_FAILED =
            "Validation failed";
}
