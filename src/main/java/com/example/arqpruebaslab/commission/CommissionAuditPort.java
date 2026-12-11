package com.example.arqpruebaslab.commission;

import java.math.BigDecimal;

public interface CommissionAuditPort {

    void recordCommission(BigDecimal amount, BigDecimal commission);
}
