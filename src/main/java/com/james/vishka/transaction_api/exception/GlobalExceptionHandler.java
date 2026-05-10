package com.james.vishka.transaction_api.exception;

import com.james.vishka.transaction_api.config.AppConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;


/**
 * Global exception handler for the Transaction API.
 * Intercepts exceptions thrown by any controller and maps them to clean, structured HTTP responses.
 * Ensures no raw stack traces or 500 errors
 * are returned to the caller due to bad input or known failure scenarios.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles bean validation failures triggered by @Valid on request bodies.
     * Returns a 400 with a map of field names to their specific error messages.
     * Example: { "description": "must not be blank", "amount": "must be greater than 0" }
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(
            MethodArgumentNotValidException ex) {

        Map<String, String> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        e -> e.getField(),
                        e -> e.getDefaultMessage(),
                        (a, b) -> a
                ));

        return buildError(HttpStatus.BAD_REQUEST, AppConstants.ERR_VALIDATION_FAILED, fieldErrors);
    }

    /**
     * Handles lookups for a transaction ID that does not exist in the database.
     * Returns a 404 with the exception message identifying the missing ID.
     */
    @ExceptionHandler(TransactionNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(TransactionNotFoundException ex) {
        return buildError(HttpStatus.NOT_FOUND, ex.getMessage(), null);
    }

    /**
     * Handles failures during currency conversion via the Treasury API.
     * Covers two scenarios:
     *   - No exchange rate data found for the requested currency
     *   - The closest available rate is more than 6 months before the transaction date
     * Returns a 422 since the request is valid but cannot be processed.
     */
    @ExceptionHandler(CurrencyConversionException.class)
    public ResponseEntity<Map<String, Object>> handleConversion(CurrencyConversionException ex) {
        return buildError(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage(), null);
    }

    /**
     * Handles currency strings that do not match any supported Treasury API
     * country_currency_desc value e.g. "Fake-Currency" or a blank value.
     * Returns a 400 with a descriptive message and a reference to the valid currency list.
     */
    @ExceptionHandler(InvalidCurrencyException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidCurrency(InvalidCurrencyException ex) {
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage(), null);
    }

    /**
     * Handles malformed JSON request bodies or fields that cannot be deserialized.
     * Specifically detects invalid LocalDate formats (e.g. "05-12-2025" instead of "2025-05-12")
     * and returns a targeted message. All other deserialization failures return a generic 400.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleMessageNotReadable(HttpMessageNotReadableException ex) {
        String message = "Invalid request format.";
        if (ex.getMessage() != null && ex.getMessage().contains("LocalDate")) {
            message = "Invalid date format for 'transactionDate'. Use YYYY-MM-DD e.g. 2026-04-08";
        }
        return buildError(HttpStatus.BAD_REQUEST, message, null);
    }

    /**
     * Handles path or query parameter values that cannot be converted to their required type.
     * Provides a specific message for UUID path variables (e.g. /transaction/not-a-uuid)
     * and a generic message for all other type mismatches.
     * Returns a 400.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String message = "Invalid value '" + ex.getValue() + "' for parameter '" + ex.getName() + "'";
        if (ex.getRequiredType() != null && ex.getRequiredType().equals(UUID.class)) {
            message = "'" + ex.getValue() + "' is not a valid UUID";
        }
        return buildError(HttpStatus.BAD_REQUEST, message, null);
    }

    /**
     * Handles requests that are missing a required query parameter.
     * Example: GET /transaction/{id} called without ?currency=
     * Returns a 400 identifying the missing parameter by name.
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, Object>> handleMissingParam(MissingServletRequestParameterException ex) {
        return buildError(HttpStatus.BAD_REQUEST,
                "Required parameter '" + ex.getParameterName() + "' is missing", null);
    }

    /**
     * Handles requests made with an HTTP method not supported by the endpoint.
     * Example: DELETE /transaction/{id} when only GET is mapped.
     * Returns a 405 identifying the unsupported method.
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        return buildError(HttpStatus.METHOD_NOT_ALLOWED,
                "HTTP method '" + ex.getMethod() + "' is not supported for this endpoint", null);
    }

    /**
     * Handles all other exceptions that are not handled by other specific handlers.
     * Returns a 500 with an unexpected error occurred message.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneral(Exception ex) {
        log.error(AppConstants.LOG_UNEXPECTED_ERROR, ex);
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, AppConstants.ERR_UNEXPECTED, null);
    }



    /**
     * Builds a consistent error response body used by all exception handlers.
     *
     * @param status  the HTTP status to return
     * @param message the top-level error message
     * @param details optional field-level detail map (used for validation errors)
     * @return a structured ResponseEntity with timestamp, status, error, and optional details
     */
    private ResponseEntity<Map<String, Object>> buildError(
            HttpStatus status, String message, Object details) {

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("error", message);
        if (details != null) body.put("details", details);
        return ResponseEntity.status(status).body(body);
    }
}
