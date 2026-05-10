package com.james.vishka.transaction_api.exception;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TransactionNotFoundExceptionTest {

    @Test
    void constructor_setsFormattedMessage() {
        String id = UUID.randomUUID().toString();

        TransactionNotFoundException ex = new TransactionNotFoundException(id);

        assertThat(ex.getMessage()).isEqualTo("Transaction not found with id: " + id);
    }

    @Test
    void isRuntimeException() {
        assertThat(new TransactionNotFoundException("some-id"))
                .isInstanceOf(RuntimeException.class);
    }
}
