package com.james.vishka.transaction_api.repository;

import com.james.vishka.transaction_api.model.Transaction;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class TransactionRepositoryTest {

    @Autowired
    private TransactionRepository transactionRepository;

    @Test
    void save_persistsTransaction_andAssignsUuid() {
        Transaction transaction = new Transaction("Hotel stay", LocalDate.of(2024, 5, 10), new BigDecimal("200.50"));

        Transaction saved = transactionRepository.save(transaction);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getDescription()).isEqualTo("Hotel stay");
        assertThat(saved.getTransactionDate()).isEqualTo(LocalDate.of(2024, 5, 10));
        assertThat(saved.getAmount()).isEqualByComparingTo("200.50");
    }

    @Test
    void findById_existingId_returnsTransaction() {
        Transaction saved = transactionRepository.save(
                new Transaction("Coffee", LocalDate.of(2024, 5, 10), new BigDecimal("5.50")));

        Optional<Transaction> result = transactionRepository.findById(saved.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(saved.getId());
        assertThat(result.get().getDescription()).isEqualTo("Coffee");
    }

    @Test
    void findById_nonExistingId_returnsEmpty() {
        Optional<Transaction> result = transactionRepository.findById(UUID.randomUUID());

        assertThat(result).isEmpty();
    }

    @Test
    void save_assignsUniqueIdPerTransaction() {
        Transaction first = transactionRepository.save(
                new Transaction("Flight", LocalDate.of(2024, 5, 10), new BigDecimal("450.00")));
        Transaction second = transactionRepository.save(
                new Transaction("Hotel", LocalDate.of(2024, 5, 11), new BigDecimal("200.00")));

        assertThat(first.getId()).isNotEqualTo(second.getId());
    }

    @Test
    void save_descriptionAtMaxLength_persists() {
        String fiftyChars = "A".repeat(50);
        Transaction transaction = new Transaction(fiftyChars, LocalDate.of(2024, 5, 10), new BigDecimal("10.00"));

        Transaction saved = transactionRepository.save(transaction);

        assertThat(saved.getDescription()).hasSize(50);
    }

    @Test
    void save_amountWithTwoDecimalPlaces_persistsExactly() {
        Transaction transaction = new Transaction("Purchase", LocalDate.of(2024, 5, 10), new BigDecimal("99.99"));

        Transaction saved = transactionRepository.save(transaction);

        assertThat(saved.getAmount()).isEqualByComparingTo("99.99");
    }
}
