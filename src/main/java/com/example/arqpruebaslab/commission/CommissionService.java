package com.example.arqpruebaslab.commission;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CommissionService {

    private static final BigDecimal TIER_1_LIMIT = new BigDecimal("100.00");
    private static final BigDecimal TIER_2_LIMIT = new BigDecimal("1000.00");

    private static final BigDecimal TIER_1_RATE = new BigDecimal("0.02");
    private static final BigDecimal TIER_2_RATE = new BigDecimal("0.05");
    private static final BigDecimal TIER_3_RATE = new BigDecimal("0.08");

    private final CommissionAuditPort auditPort;

    public CommissionService(CommissionAuditPort auditPort) {
        this.auditPort = auditPort;
    }

    public BigDecimal calculateCommission(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount must not be null or negative");
        }

        BigDecimal rate = resolveRate(amount);
        BigDecimal commission = amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        auditPort.recordCommission(amount, commission);
        return commission;
    }

    private BigDecimal resolveRate(BigDecimal amount) {
        if (amount.compareTo(TIER_1_LIMIT) <= 0) {
            return TIER_1_RATE;
        }
        if (amount.compareTo(TIER_2_LIMIT) <= 0) {
            return TIER_2_RATE;
        }
        return TIER_3_RATE;
    }
}
