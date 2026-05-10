package com.james.vishka.transaction_api.exception;

import com.james.vishka.transaction_api.config.AppConstants;

public class TransactionNotFoundException extends RuntimeException {
    public TransactionNotFoundException(String id) {
        super(String.format(AppConstants.ERR_PURCHASE_NOT_FOUND, id));
    }
}
