package com.antcapital.loan.models;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Objects;

@Entity
@Table(name = "applications")
public class Application {

    @Id
    @Column(name = "applicationid", length = 36)
    private String applicationId;

    @Column(name = "loantype", nullable = false, length = 10)
    private String loanType;

    @Column(name = "amount")
    private Long amount;

    @Column(name = "customerid")
    private Long customerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "applicationstatus", length = 10)
    private ApplicationStatus applicationStatus;

    public Application() {
    }

    public Application(String applicationId, String loanType, Long amount, Long customerId,
                       ApplicationStatus applicationStatus) {
        this.applicationId = applicationId;
        this.loanType = loanType;
        this.amount = amount;
        this.customerId = customerId;
        this.applicationStatus = applicationStatus;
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

    public ApplicationStatus getApplicationStatus() {
        return applicationStatus;
    }

    public void setApplicationStatus(ApplicationStatus applicationStatus) {
        this.applicationStatus = applicationStatus;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Application)) {
            return false;
        }
        Application that = (Application) o;
        return Objects.equals(applicationId, that.applicationId)
                && Objects.equals(loanType, that.loanType)
                && Objects.equals(amount, that.amount)
                && Objects.equals(customerId, that.customerId)
                && applicationStatus == that.applicationStatus;
    }

    @Override
    public int hashCode() {
        return Objects.hash(applicationId, loanType, amount, customerId, applicationStatus);
    }

    @Override
    public String toString() {
        return "Application{"
                + "applicationId='" + applicationId + '\''
                + ", loanType='" + loanType + '\''
                + ", amount=" + amount
                + ", customerId=" + customerId
                + ", applicationStatus=" + applicationStatus
                + '}';
    }
}
