package com.antcapital.loan.processor.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

@ConfigurationProperties(prefix = "app")
public class ProcessorProperties {

    private final Credit credit = new Credit();
    private final Rabbit rabbit = new Rabbit();
    private final Async async = new Async();

    public Credit getCredit() {
        return credit;
    }

    public Rabbit getRabbit() {
        return rabbit;
    }

    public Async getAsync() {
        return async;
    }

    public static class Credit {
        private int ficoCutoff = 650;
        private BigDecimal platinumBonusPct = new BigDecimal("5");

        public int getFicoCutoff() {
            return ficoCutoff;
        }

        public void setFicoCutoff(int ficoCutoff) {
            this.ficoCutoff = ficoCutoff;
        }

        public BigDecimal getPlatinumBonusPct() {
            return platinumBonusPct;
        }

        public void setPlatinumBonusPct(BigDecimal platinumBonusPct) {
            this.platinumBonusPct = platinumBonusPct;
        }
    }

    public static class Rabbit {
        private String approvedQueue = "approved.queue";

        public String getApprovedQueue() {
            return approvedQueue;
        }

        public void setApprovedQueue(String approvedQueue) {
            this.approvedQueue = approvedQueue;
        }
    }

    public static class Async {
        private int poolSize = 8;

        public int getPoolSize() {
            return poolSize;
        }

        public void setPoolSize(int poolSize) {
            this.poolSize = poolSize;
        }
    }
}
