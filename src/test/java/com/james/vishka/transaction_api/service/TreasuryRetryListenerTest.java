package com.james.vishka.transaction_api.service;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;
import org.springframework.retry.RetryCallback;
import org.springframework.retry.RetryContext;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TreasuryRetryListenerTest {

    @Mock
    private RetryContext retryContext;

    @Mock
    private RetryCallback<?, ?> retryCallback;

    @InjectMocks
    private TreasuryRetryListener listener;

    private ListAppender<ILoggingEvent> listAppender;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(listener, "maxAttempts", 3);
        ReflectionTestUtils.setField(listener, "waitSeconds", 3);

        Logger logger = (Logger) LoggerFactory.getLogger(TreasuryRetryListener.class);
        listAppender = new ListAppender<>();
        listAppender.start();
        logger.addAppender(listAppender);
    }

    @AfterEach
    void tearDown() {
        Logger logger = (Logger) LoggerFactory.getLogger(TreasuryRetryListener.class);
        logger.detachAppender(listAppender);
    }

    // ── onError ───────────────────────────────────────────────────────────────

    @Test
    void onError_firstAttemptFails_logsWarn() {
        when(retryContext.getRetryCount()).thenReturn(1); // 1 < 3 → retry upcoming

        listener.onError(retryContext, retryCallback, new RuntimeException("API unavailable"));

        assertThat(listAppender.list).hasSize(1);
        assertThat(listAppender.list.get(0).getLevel()).isEqualTo(Level.WARN);
    }

    @Test
    void onError_secondAttemptFails_logsWarn() {
        when(retryContext.getRetryCount()).thenReturn(2); // 2 < 3 → one retry remaining

        listener.onError(retryContext, retryCallback, new RuntimeException("API unavailable"));

        assertThat(listAppender.list).hasSize(1);
        assertThat(listAppender.list.get(0).getLevel()).isEqualTo(Level.WARN);
    }

    @Test
    void onError_finalAttemptFails_doesNotLog() {
        when(retryContext.getRetryCount()).thenReturn(3); // 3 == maxAttempts → @Recover handles it

        listener.onError(retryContext, retryCallback, new RuntimeException("API unavailable"));

        assertThat(listAppender.list).isEmpty();
    }

    @Test
    void onError_logMessageContainsAttemptDetails() {
        when(retryContext.getRetryCount()).thenReturn(1);

        listener.onError(retryContext, retryCallback, new RuntimeException("503 Service Unavailable"));

        String message = listAppender.list.get(0).getFormattedMessage();
        assertThat(message)
                .contains("1")         // failed attempt
                .contains("3")         // maxAttempts
                .contains("3")         // waitSeconds
                .contains("503 Service Unavailable");
    }

    @Test
    void onError_neverThrows() {
        when(retryContext.getRetryCount()).thenReturn(1);

        assertThatCode(() -> listener.onError(retryContext, retryCallback, new RuntimeException("error")))
                .doesNotThrowAnyException();
    }

    @Test
    void onError_neverThrows_onFinalAttempt() {
        when(retryContext.getRetryCount()).thenReturn(3);

        assertThatCode(() -> listener.onError(retryContext, retryCallback, new RuntimeException("error")))
                .doesNotThrowAnyException();
    }
}
