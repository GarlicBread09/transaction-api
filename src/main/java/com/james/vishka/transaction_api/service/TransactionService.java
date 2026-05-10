package com.james.vishka.transaction_api.service;

import com.james.vishka.transaction_api.config.AppConstants;
import com.james.vishka.transaction_api.dto.TransactionRequest;
import com.james.vishka.transaction_api.dto.TransactionResponse;
import com.james.vishka.transaction_api.exception.TransactionNotFoundException;
import com.james.vishka.transaction_api.model.SupportedCurrency;
import com.james.vishka.transaction_api.model.Transaction;
import com.james.vishka.transaction_api.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {

    private final TransactionRepository transactionRepository;

    private final TreasuryExchangeRateService treasuryExchangeRateService;

    public TransactionResponse saveTransaction(TransactionRequest transactionRequest) {
        BigDecimal roundAmount = transactionRequest.getAmount().setScale(2, RoundingMode.HALF_UP);
        log.info(AppConstants.LOG_PURCHASE_SAVING, transactionRequest.getDescription(), transactionRequest.getTransactionDate(), roundAmount);

        Transaction transaction = new Transaction(transactionRequest.getDescription(), transactionRequest.getTransactionDate(), roundAmount);
        Transaction saved = transactionRepository.save(transaction);

        log.info(AppConstants.LOG_PURCHASE_SAVED, saved.getId());
        return new TransactionResponse(saved.getId(), saved.getDescription(), saved.getTransactionDate(), saved.getAmount());
    }

    public TransactionResponse getTransactionDetails(UUID id, SupportedCurrency currency) {
        log.info(AppConstants.LOG_PURCHASE_FETCHING, id, currency.getTreasuryValue());

        Transaction transaction = transactionRepository.findById(id).orElseThrow(() -> new TransactionNotFoundException(id.toString()));

        BigDecimal exchangeRate = treasuryExchangeRateService.getExchangeRate(currency.getTreasuryValue(), transaction.getTransactionDate());
        BigDecimal convertedAmount = transaction.getAmount().multiply(exchangeRate).setScale(2, RoundingMode.HALF_UP);

        log.info(AppConstants.LOG_PURCHASE_CONVERTED, transaction.getId(), transaction.getAmount(), convertedAmount, currency.getTreasuryValue(), exchangeRate);
        return new TransactionResponse(transaction.getId(), transaction.getDescription(), transaction.getTransactionDate(), transaction.getAmount(), currency.getTreasuryValue(), exchangeRate, convertedAmount);
    }
}
