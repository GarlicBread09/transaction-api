package com.james.vishka.transaction_api.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CurrencyConversionExceptionTest {

    @Test
    void constructor_setsMessage() {
        CurrencyConversionException ex = new CurrencyConversionException("no exchange rate data found");

        assertThat(ex.getMessage()).isEqualTo("no exchange rate data found");
    }

    @Test
    void isRuntimeException() {
        assertThat(new CurrencyConversionException("error"))
                .isInstanceOf(RuntimeException.class);
    }
}
