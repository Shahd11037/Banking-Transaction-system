package com.bank.service;

import com.bank.model.Transaction;
import com.bank.model.TransactionType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FraudDetectionServiceTest {

    @Mock
    private AuditService auditService;

    @Test
    void flagsThresholdExcessFiveTimesAverageAndHighVelocity() {
        FraudDetectionService fraudService = new FraudDetectionService(
                auditService,
                new BigDecimal("10000.00"),
                new BigDecimal("5.0"),
                5);

        LocalDateTime now = LocalDateTime.now();
        List<Transaction> history = List.of(
                new Transaction(1, TransactionType.DEPOSIT, new BigDecimal("100.00"), now.minusSeconds(10), "ACC1"),
                new Transaction(2, TransactionType.DEPOSIT, new BigDecimal("100.00"), now.minusSeconds(20), "ACC1"),
                new Transaction(3, TransactionType.DEPOSIT, new BigDecimal("100.00"), now.minusSeconds(30), "ACC1"),
                new Transaction(4, TransactionType.DEPOSIT, new BigDecimal("100.00"), now.minusSeconds(40), "ACC1"),
                new Transaction(5, TransactionType.DEPOSIT, new BigDecimal("100.00"), now.minusSeconds(50), "ACC1")
        );

        List<String> reasons = fraudService.evaluate("alice", "ACC1", new BigDecimal("12000.00"), history, now);

        assertEquals(3, reasons.size());
        verify(auditService).log(eq("alice"), eq("FRAUD_ALERT"), contains("exceeds threshold"),
                eq("ACC1"), eq(AuditService.FLAG_SUSPICIOUS));
    }

    @Test
    void cleanTransactionProducesNoAlerts() {
        FraudDetectionService fraudService = new FraudDetectionService(auditService);
        LocalDateTime now = LocalDateTime.now();
        List<Transaction> history = List.of(
                new Transaction(1, TransactionType.DEPOSIT, new BigDecimal("100.00"), now.minusHours(2), "ACC1")
        );

        List<String> reasons = fraudService.evaluate("alice", "ACC1", new BigDecimal("200.00"), history, now);

        assertTrue(reasons.isEmpty());
        verifyNoInteractions(auditService);
    }
}
