package com.antcapital.loan.queuereader.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public class QueueReaderProperties {

    private final Rabbit rabbit = new Rabbit();

    public Rabbit getRabbit() {
        return rabbit;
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
}
