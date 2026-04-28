package com.antcapital.loan.models;

import java.util.Objects;

public class LoanApplicationMessage {

    private String applicationId;
    private String loanType;
    private Long amount;
    private Long customerId;

    public LoanApplicationMessage() {
    }

    public LoanApplicationMessage(String applicationId, String loanType, Long amount, Long customerId) {
        this.applicationId = applicationId;
        this.loanType = loanType;
        this.amount = amount;
        this.customerId = customerId;
    }

    public String getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(String applicationId) {
        this.applicationId = applicationId;
    }

    public String getLoanType() {
        return loanType;
    }

    public void setLoanType(String loanType) {
        this.loanType = loanType;
    }

    public Long getAmount() {
        return amount;
    }

    public void setAmount(Long amount) {
        this.amount = amount;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LoanApplicationMessage)) {
            return false;
        }
        LoanApplicationMessage that = (LoanApplicationMessage) o;
        return Objects.equals(applicationId, that.applicationId)
                && Objects.equals(loanType, that.loanType)
                && Objects.equals(amount, that.amount)
                && Objects.equals(customerId, that.customerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(applicationId, loanType, amount, customerId);
    }

    @Override
    public String toString() {
        return "LoanApplicationMessage{"
                + "applicationId='" + applicationId + '\''
                + ", loanType='" + loanType + '\''
                + ", amount=" + amount
                + ", customerId=" + customerId
                + '}';
    }
}
