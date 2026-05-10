package com.james.vishka.transaction_api.service;

import com.james.vishka.transaction_api.dto.TransactionRequest;
import com.james.vishka.transaction_api.dto.TransactionResponse;
import com.james.vishka.transaction_api.exception.CurrencyConversionException;
import com.james.vishka.transaction_api.exception.TransactionNotFoundException;
import com.james.vishka.transaction_api.model.SupportedCurrency;
import com.james.vishka.transaction_api.model.Transaction;
import com.james.vishka.transaction_api.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private TreasuryExchangeRateService treasuryExchangeRateService;

    @InjectMocks
    private TransactionService transactionService;

    // ── saveTransaction ───────────────────────────────────────────────────────

    @Test
    void saveTransaction_validRequest_returnsSavedResponse() {
        UUID id = UUID.randomUUID();
        TransactionRequest request = buildRequest("Hotel stay", LocalDate.of(2024, 5, 10), new BigDecimal("200.50"));

        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> {
            Transaction t = inv.getArgument(0);
            t.setId(id);
            return t;
        });

        TransactionResponse response = transactionService.saveTransaction(request);

        assertThat(response.getId()).isEqualTo(id);
        assertThat(response.getDescription()).isEqualTo("Hotel stay");
        assertThat(response.getTransactionDate()).isEqualTo(LocalDate.of(2024, 5, 10));
        assertThat(response.getOriginalCurrency()).isEqualTo("USD");
        assertThat(response.getOriginalAmount()).isEqualByComparingTo("200.50");
        assertThat(response.getTargetCurrency()).isNull();
        assertThat(response.getExchangeRate()).isNull();
        assertThat(response.getConvertedAmount()).isNull();
    }

    @Test
    void saveTransaction_amountRoundedToTwoDecimalPlaces() {
        TransactionRequest request = buildRequest("Coffee", LocalDate.of(2024, 5, 10), new BigDecimal("5.555"));

        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> {
            Transaction t = inv.getArgument(0);
            t.setId(UUID.randomUUID());
            return t;
        });

        TransactionResponse response = transactionService.saveTransaction(request);

        assertThat(response.getOriginalAmount()).isEqualByComparingTo("5.56");
    }

    @Test
    void saveTransaction_amountRoundedDownWhenFractionBelowHalf() {
        TransactionRequest request = buildRequest("Coffee", LocalDate.of(2024, 5, 10), new BigDecimal("5.554"));

        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> {
            Transaction t = inv.getArgument(0);
            t.setId(UUID.randomUUID());
            return t;
        });

        TransactionResponse response = transactionService.saveTransaction(request);

        assertThat(response.getOriginalAmount()).isEqualByComparingTo("5.55");
    }

    // ── getTransactionDetails ─────────────────────────────────────────────────

    @Test
    void getTransactionDetails_validIdAndCurrency_returnsConvertedResponse() {
        UUID id = UUID.randomUUID();
        Transaction transaction = buildTransaction(id, "Hotel stay", LocalDate.of(2024, 5, 10), new BigDecimal("200.50"));

        when(transactionRepository.findById(id)).thenReturn(Optional.of(transaction));
        when(treasuryExchangeRateService.getExchangeRate("Canada-Dollar", LocalDate.of(2024, 5, 10)))
                .thenReturn(new BigDecimal("1.36"));

        TransactionResponse response = transactionService.getTransactionDetails(id, SupportedCurrency.CANADA_DOLLAR);

        assertThat(response.getId()).isEqualTo(id);
        assertThat(response.getDescription()).isEqualTo("Hotel stay");
        assertThat(response.getOriginalCurrency()).isEqualTo("USD");
        assertThat(response.getOriginalAmount()).isEqualByComparingTo("200.50");
        assertThat(response.getTargetCurrency()).isEqualTo("Canada-Dollar");
        assertThat(response.getExchangeRate()).isEqualByComparingTo("1.36");
        assertThat(response.getConvertedAmount()).isEqualByComparingTo("272.68");
    }

    @Test
    void getTransactionDetails_convertedAmountRoundedToTwoDecimalPlaces() {
        UUID id = UUID.randomUUID();
        Transaction transaction = buildTransaction(id, "Purchase", LocalDate.of(2024, 5, 10), new BigDecimal("100.00"));

        when(transactionRepository.findById(id)).thenReturn(Optional.of(transaction));
        when(treasuryExchangeRateService.getExchangeRate("Japan-Yen", LocalDate.of(2024, 5, 10)))
                .thenReturn(new BigDecimal("153.455"));

        TransactionResponse response = transactionService.getTransactionDetails(id, SupportedCurrency.JAPAN_YEN);

        // 100.00 * 153.455 = 15345.5 → HALF_UP → 15345.50
        assertThat(response.getConvertedAmount()).isEqualByComparingTo("15345.50");
    }

    @Test
    void getTransactionDetails_transactionNotFound_throwsTransactionNotFoundException() {
        UUID id = UUID.randomUUID();
        when(transactionRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transactionService.getTransactionDetails(id, SupportedCurrency.CANADA_DOLLAR))
                .isInstanceOf(TransactionNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    @Test
    void getTransactionDetails_exchangeRateServiceThrows_propagatesException() {
        UUID id = UUID.randomUUID();
        Transaction transaction = buildTransaction(id, "Hotel stay", LocalDate.of(2024, 5, 10), new BigDecimal("200.50"));

        when(transactionRepository.findById(id)).thenReturn(Optional.of(transaction));
        when(treasuryExchangeRateService.getExchangeRate(any(), any()))
                .thenThrow(new CurrencyConversionException("no exchange rate data found"));

        assertThatThrownBy(() -> transactionService.getTransactionDetails(id, SupportedCurrency.CANADA_DOLLAR))
                .isInstanceOf(CurrencyConversionException.class)
                .hasMessageContaining("no exchange rate data found");
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private TransactionRequest buildRequest(String description, LocalDate date, BigDecimal amount) {
        TransactionRequest request = new TransactionRequest();
        request.setDescription(description);
        request.setTransactionDate(date);
        request.setAmount(amount);
        request.setCurrency("USD");
        return request;
    }

    private Transaction buildTransaction(UUID id, String description, LocalDate date, BigDecimal amount) {
        Transaction transaction = new Transaction(description, date, amount);
        transaction.setId(id);
        return transaction;
    }
}
