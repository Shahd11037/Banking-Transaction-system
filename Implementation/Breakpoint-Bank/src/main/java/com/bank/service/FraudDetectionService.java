package com.bank.service;

import com.bank.model.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Evaluates transactions for anomalous patterns without blocking legitimate execution.
 * Flags operations exceeding average multiples, high velocity, or a fixed monetary threshold.
 */
public class FraudDetectionService {

    /** Default single-transaction threshold above which operations are flagged. */
    public static final BigDecimal DEFAULT_AMOUNT_THRESHOLD = new BigDecimal("10000.00");
    /** Default multiplier over historical average transaction amount. */
    public static final BigDecimal DEFAULT_AVERAGE_MULTIPLIER = new BigDecimal("5.0");
    /** Default maximum operations allowed in a 1-minute window before flagging. */
    public static final int DEFAULT_MAX_OPS_PER_MINUTE = 5;
    private static final int VELOCITY_WINDOW_SECONDS = 60;

    private static final Logger LOGGER = LoggerFactory.getLogger(FraudDetectionService.class);

    private final BigDecimal amountThreshold;
    private final BigDecimal averageMultiplier;
    private final int maxOpsPerMinute;
    private final AuditService auditService;

    /**
     * Constructs a FraudDetectionService with default thresholds.
     *
     * @param auditService audit service used to persist suspicious alerts
     */
    public FraudDetectionService(AuditService auditService) {
        this(auditService, DEFAULT_AMOUNT_THRESHOLD, DEFAULT_AVERAGE_MULTIPLIER, DEFAULT_MAX_OPS_PER_MINUTE);
    }

    /**
     * Constructs a FraudDetectionService with configurable thresholds.
     *
     * @param auditService      audit service
     * @param amountThreshold   absolute transaction threshold
     * @param averageMultiplier multiplier over historical average
     * @param maxOpsPerMinute   velocity limit per minute
     */
    public FraudDetectionService(AuditService auditService,
                                 BigDecimal amountThreshold,
                                 BigDecimal averageMultiplier,
                                 int maxOpsPerMinute) {
        this.auditService = auditService;
        this.amountThreshold = amountThreshold != null ? amountThreshold : DEFAULT_AMOUNT_THRESHOLD;
        this.averageMultiplier = averageMultiplier != null ? averageMultiplier : DEFAULT_AVERAGE_MULTIPLIER;
        this.maxOpsPerMinute = maxOpsPerMinute > 0 ? maxOpsPerMinute : DEFAULT_MAX_OPS_PER_MINUTE;
    }

    /**
     * Inspects a transaction against prior account history and logs a {@code SUSPICIOUS}
     * audit entry at WARN level if any rule triggers.
     *
     * @param username      acting user
     * @param accountNumber target account number
     * @param amount        operation amount
     * @param history       existing transactions for the account (prior to or including current)
     * @param now           evaluation timestamp
     * @return list of triggered fraud rule descriptions (empty if clean)
     */
    public List<String> evaluate(String username,
                                 String accountNumber,
                                 BigDecimal amount,
                                 List<Transaction> history,
                                 LocalDateTime now) {
        List<String> reasons = new ArrayList<>();
        if (amount == null) {
            return reasons;
        }

        if (amount.compareTo(amountThreshold) > 0) {
            reasons.add("Amount " + amount + " exceeds threshold " + amountThreshold);
        }

        List<Transaction> safeHistory = history != null ? history : List.of();
        if (!safeHistory.isEmpty()) {
            BigDecimal sum = safeHistory.stream()
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal average = sum.divide(BigDecimal.valueOf(safeHistory.size()), 2, RoundingMode.HALF_UP);
            BigDecimal limit = average.multiply(averageMultiplier);
            if (average.compareTo(BigDecimal.ZERO) > 0 && amount.compareTo(limit) > 0) {
                reasons.add("Amount " + amount + " exceeds " + averageMultiplier + "x average (" + average + ")");
            }
        }

        LocalDateTime referenceTime = now != null ? now : LocalDateTime.now();
        LocalDateTime windowStart = referenceTime.minusSeconds(VELOCITY_WINDOW_SECONDS);
        long recentOps = safeHistory.stream()
                .filter(tx -> tx.getDate() != null && !tx.getDate().isBefore(windowStart))
                .count();
        if (recentOps >= maxOpsPerMinute) {
            reasons.add("High frequency: " + (recentOps + 1) + " operations within 1 minute");
        }

        if (!reasons.isEmpty()) {
            String detail = String.join("; ", reasons);
            LOGGER.warn("Suspicious activity detected on account {}: {}", accountNumber, detail);
            if (auditService != null) {
                auditService.log(username, "FRAUD_ALERT", detail, accountNumber, AuditService.FLAG_SUSPICIOUS);
            }
        }
        return reasons;
    }
}
