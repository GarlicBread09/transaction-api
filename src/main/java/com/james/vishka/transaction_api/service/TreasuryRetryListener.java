package com.james.vishka.transaction_api.service;

import com.james.vishka.transaction_api.config.AppConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.retry.RetryCallback;
import org.springframework.retry.RetryContext;
import org.springframework.retry.RetryListener;
import org.springframework.stereotype.Component;

@Component("treasuryRetryListener")
@Slf4j
public class TreasuryRetryListener implements RetryListener {

    @Value("${treasury.api.retry.max-attempts}")
    private int maxAttempts;

    @Value("${treasury.api.retry.wait-seconds}")
    private int waitSeconds;

    @Override
    public <T, E extends Throwable> void onError(RetryContext context, RetryCallback<T, E> callback, Throwable throwable) {
        int failedAttempt = context.getRetryCount();
        if (failedAttempt < maxAttempts) {
            log.warn(AppConstants.LOG_EXCHANGE_RATE_RETRY, failedAttempt, maxAttempts, waitSeconds, throwable.getMessage());
        }
    }
}
