package com.antcapital.loan.processor.policy;

public class NeedsReview extends CreditDecision {

    private final String reason;

    public NeedsReview(String applicationId, String reason) {
        super(applicationId);
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }
}
