package com.antcapital.loan.processor.policy;

public abstract class CreditDecision {

    private final String applicationId;

    protected CreditDecision(String applicationId) {
        this.applicationId = applicationId;
    }

    public String getApplicationId() {
        return applicationId;
    }
}
