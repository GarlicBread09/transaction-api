package com.james.vishka.transaction_api.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    // ── handleValidationErrors ────────────────────────────────────────────────

    @Test
    void handleValidationErrors_returns400WithFieldDetails() {
        FieldError fieldError = new FieldError("transactionRequest", "amount", "Transaction amount is required");
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);

        ResponseEntity<Map<String, Object>> response = handler.handleValidationErrors(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).containsKey("timestamp");
        assertThat(response.getBody().get("status")).isEqualTo(400);
        assertThat(response.getBody().get("error")).isEqualTo("Validation failed");
        assertThat(response.getBody()).containsKey("details");

        @SuppressWarnings("unchecked")
        Map<String, String> details = (Map<String, String>) response.getBody().get("details");
        assertThat(details).containsEntry("amount", "Transaction amount is required");
    }

    @Test
    void handleValidationErrors_multipleFieldErrors_capturesAll() {
        FieldError amountError = new FieldError("req", "amount", "required");
        FieldError descriptionError = new FieldError("req", "description", "must not be blank");
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(amountError, descriptionError));
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);

        ResponseEntity<Map<String, Object>> response = handler.handleValidationErrors(ex);

        @SuppressWarnings("unchecked")
        Map<String, String> details = (Map<String, String>) response.getBody().get("details");
        assertThat(details).containsKeys("amount", "description");
    }

    // ── handleNotFound ────────────────────────────────────────────────────────

    @Test
    void handleNotFound_returns404WithMessage() {
        TransactionNotFoundException ex = new TransactionNotFoundException("abc-123");

        ResponseEntity<Map<String, Object>> response = handler.handleNotFound(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().get("status")).isEqualTo(404);
        assertThat(response.getBody().get("error").toString()).contains("abc-123");
        assertThat(response.getBody()).doesNotContainKey("details");
    }

    // ── handleConversion ──────────────────────────────────────────────────────

    @Test
    void handleConversion_returns422WithMessage() {
        CurrencyConversionException ex = new CurrencyConversionException("no exchange rate data found");

        ResponseEntity<Map<String, Object>> response = handler.handleConversion(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        assertThat(response.getBody().get("status")).isEqualTo(422);
        assertThat(response.getBody().get("error")).isEqualTo("no exchange rate data found");
        assertThat(response.getBody()).doesNotContainKey("details");
    }

    // ── handleInvalidCurrency ─────────────────────────────────────────────────

    @Test
    void handleInvalidCurrency_returns400WithMessage() {
        InvalidCurrencyException ex = new InvalidCurrencyException("'Fake-Currency' is not a supported currency");

        ResponseEntity<Map<String, Object>> response = handler.handleInvalidCurrency(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().get("status")).isEqualTo(400);
        assertThat(response.getBody().get("error")).isEqualTo("'Fake-Currency' is not a supported currency");
        assertThat(response.getBody()).doesNotContainKey("details");
    }

    // ── handleMessageNotReadable ──────────────────────────────────────────────

    @Test
    void handleMessageNotReadable_localDateInMessage_returnsDateFormatError() {
        HttpMessageNotReadableException ex = mock(HttpMessageNotReadableException.class);
        when(ex.getMessage()).thenReturn("JSON parse error: Cannot deserialize value of type `LocalDate`");

        ResponseEntity<Map<String, Object>> response = handler.handleMessageNotReadable(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().get("error").toString()).contains("YYYY-MM-DD");
    }

    @Test
    void handleMessageNotReadable_genericError_returnsGenericMessage() {
        HttpMessageNotReadableException ex = mock(HttpMessageNotReadableException.class);
        when(ex.getMessage()).thenReturn("Required request body is missing");

        ResponseEntity<Map<String, Object>> response = handler.handleMessageNotReadable(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().get("error")).isEqualTo("Invalid request format.");
    }

    @Test
    void handleMessageNotReadable_nullMessage_returnsGenericMessage() {
        HttpMessageNotReadableException ex = mock(HttpMessageNotReadableException.class);
        when(ex.getMessage()).thenReturn(null);

        ResponseEntity<Map<String, Object>> response = handler.handleMessageNotReadable(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().get("error")).isEqualTo("Invalid request format.");
    }

    // ── handleTypeMismatch ────────────────────────────────────────────────────

    @Test
    void handleTypeMismatch_uuidType_returnsUuidError() {
        MethodArgumentTypeMismatchException ex = mock(MethodArgumentTypeMismatchException.class);
        when(ex.getValue()).thenReturn("not-a-uuid");
        when(ex.getName()).thenReturn("id");
        when(ex.getRequiredType()).thenReturn((Class) UUID.class);

        ResponseEntity<Map<String, Object>> response = handler.handleTypeMismatch(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().get("error")).isEqualTo("'not-a-uuid' is not a valid UUID");
    }

    @Test
    void handleTypeMismatch_nonUuidType_returnsGenericError() {
        MethodArgumentTypeMismatchException ex = mock(MethodArgumentTypeMismatchException.class);
        when(ex.getValue()).thenReturn("bad-value");
        when(ex.getName()).thenReturn("amount");
        when(ex.getRequiredType()).thenReturn((Class) Integer.class);

        ResponseEntity<Map<String, Object>> response = handler.handleTypeMismatch(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().get("error")).isEqualTo("Invalid value 'bad-value' for parameter 'amount'");
    }

    // ── handleMissingParam ────────────────────────────────────────────────────

    @Test
    void handleMissingParam_returns400WithParamName() throws Exception {
        MissingServletRequestParameterException ex = new MissingServletRequestParameterException("currency", "String");

        ResponseEntity<Map<String, Object>> response = handler.handleMissingParam(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().get("error")).isEqualTo("Required parameter 'currency' is missing");
    }

    // ── handleMethodNotSupported ──────────────────────────────────────────────

    @Test
    void handleMethodNotSupported_returns405WithMethod() {
        HttpRequestMethodNotSupportedException ex = new HttpRequestMethodNotSupportedException("DELETE");

        ResponseEntity<Map<String, Object>> response = handler.handleMethodNotSupported(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED);
        assertThat(response.getBody().get("status")).isEqualTo(405);
        assertThat(response.getBody().get("error")).isEqualTo("HTTP method 'DELETE' is not supported for this endpoint");
    }

    // ── handleGeneral ─────────────────────────────────────────────────────────

    @Test
    void handleGeneral_returns500WithGenericMessage() {
        RuntimeException ex = new RuntimeException("something went wrong");

        ResponseEntity<Map<String, Object>> response = handler.handleGeneral(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody().get("status")).isEqualTo(500);
        assertThat(response.getBody().get("error")).isEqualTo("An unexpected error occurred");
        assertThat(response.getBody()).doesNotContainKey("details");
    }

    // ── response structure ────────────────────────────────────────────────────

    @Test
    void allResponses_containTimestampAndStatus() {
        ResponseEntity<Map<String, Object>> response = handler.handleNotFound(
                new TransactionNotFoundException("any-id"));

        assertThat(response.getBody()).containsKey("timestamp");
        assertThat(response.getBody()).containsKey("status");
        assertThat(response.getBody()).containsKey("error");
    }
}
