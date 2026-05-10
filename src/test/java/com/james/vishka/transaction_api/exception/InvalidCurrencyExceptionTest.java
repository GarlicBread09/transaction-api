package com.james.vishka.transaction_api.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InvalidCurrencyExceptionTest {

    @Test
    void constructor_setsMessage() {
        InvalidCurrencyException ex = new InvalidCurrencyException("'Fake-Currency' is not a supported currency");

        assertThat(ex.getMessage()).isEqualTo("'Fake-Currency' is not a supported currency");
    }

    @Test
    void isRuntimeException() {
        assertThat(new InvalidCurrencyException("error"))
                .isInstanceOf(RuntimeException.class);
    }
}
