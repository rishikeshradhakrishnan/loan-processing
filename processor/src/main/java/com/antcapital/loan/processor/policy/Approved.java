package com.antcapital.loan.processor.policy;

import java.math.BigDecimal;

public class Approved extends CreditDecision {

    private final BigDecimal adjustedAmount;

    public Approved(String applicationId, BigDecimal adjustedAmount) {
        super(applicationId);
        this.adjustedAmount = adjustedAmount;
    }

    public BigDecimal getAdjustedAmount() {
        return adjustedAmount;
    }
}
