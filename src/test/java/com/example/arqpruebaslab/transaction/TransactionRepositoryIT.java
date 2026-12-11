package com.example.arqpruebaslab.transaction;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class TransactionRepositoryIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @Autowired
    private TransactionRepository transactionRepository;

    @Test
    void shouldFindTransactionsWithinExactDateRangeOrderedAscending() {
        LocalDateTime start = LocalDateTime.of(2026, 6, 1, 0, 0, 0);
        LocalDateTime end = LocalDateTime.of(2026, 6, 30, 23, 59, 59);

        Transaction beforeRange = new Transaction(
                new BigDecimal("50.00"), "COMPLETED", start.minusSeconds(1));
        Transaction atStart = new Transaction(
                new BigDecimal("100.00"), "COMPLETED", start);
        Transaction insideLater = new Transaction(
                new BigDecimal("300.00"), "PENDING", LocalDateTime.of(2026, 6, 20, 14, 30, 0));
        Transaction insideEarlier = new Transaction(
                new BigDecimal("200.00"), "COMPLETED", LocalDateTime.of(2026, 6, 10, 9, 15, 0));
        Transaction atEnd = new Transaction(
                new BigDecimal("400.00"), "COMPLETED", end);
        Transaction afterRange = new Transaction(
                new BigDecimal("500.00"), "FAILED", end.plusSeconds(1));

        transactionRepository.saveAllAndFlush(
                List.of(beforeRange, atStart, insideLater, insideEarlier, atEnd, afterRange));

        List<Transaction> result = transactionRepository.findByCreatedAtBetweenOrderByCreatedAtAsc(start, end);

        assertThat(result)
                .hasSize(4)
                .extracting(Transaction::getAmount)
                .containsExactly(
                        new BigDecimal("100.00"),
                        new BigDecimal("200.00"),
                        new BigDecimal("300.00"),
                        new BigDecimal("400.00"));

        assertThat(result)
                .extracting(Transaction::getCreatedAt)
                .containsExactly(
                        start,
                        LocalDateTime.of(2026, 6, 10, 9, 15, 0),
                        LocalDateTime.of(2026, 6, 20, 14, 30, 0),
                        end);
    }
}
