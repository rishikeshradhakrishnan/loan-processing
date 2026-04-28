package com.antcapital.loan.processor.service;

import java.util.ArrayList;
import java.util.List;

public class CreditCheckResult {

    private int total;
    private int approved;
    private int rejected;
    private int needsReview;
    private List<String> approvedIds = new ArrayList<>();

    public CreditCheckResult() {
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getApproved() {
        return approved;
    }

    public void setApproved(int approved) {
        this.approved = approved;
    }

    public int getRejected() {
        return rejected;
    }

    public void setRejected(int rejected) {
        this.rejected = rejected;
    }

    public int getNeedsReview() {
        return needsReview;
    }

    public void setNeedsReview(int needsReview) {
        this.needsReview = needsReview;
    }

    public List<String> getApprovedIds() {
        return approvedIds;
    }

    public void setApprovedIds(List<String> approvedIds) {
        this.approvedIds = approvedIds;
    }
}
