package com.antcapital.loan.processor.service;

public class UnderwriteResult {

    private int published;

    public UnderwriteResult() {
    }

    public UnderwriteResult(int published) {
        this.published = published;
    }

    public int getPublished() {
        return published;
    }

    public void setPublished(int published) {
        this.published = published;
    }
}
