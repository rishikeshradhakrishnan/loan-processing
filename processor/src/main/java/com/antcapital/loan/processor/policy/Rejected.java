package com.antcapital.loan.processor.policy;

public class Rejected extends CreditDecision {

    private final String reason;

    public Rejected(String applicationId, String reason) {
        super(applicationId);
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }
}
