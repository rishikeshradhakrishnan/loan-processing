package com.antcapital.loan.verification.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;

@Validated
@ConfigurationProperties(prefix = "app")
public class VerificationProperties {

    private final Rabbit rabbit = new Rabbit();
    private final Verification verification = new Verification();

    public Rabbit getRabbit() {
        return rabbit;
    }

    public Verification getVerification() {
        return verification;
    }

    public static class Rabbit {
        @NotBlank
        private String applicationsQueue = "applications.queue";

        public String getApplicationsQueue() {
            return applicationsQueue;
        }

        public void setApplicationsQueue(String applicationsQueue) {
            this.applicationsQueue = applicationsQueue;
        }
    }

    public static class Verification {
        @Min(0)
        private long delayMinMs = 100L;
        @Min(0)
        private long delayMaxMs = 1000L;
        @NotBlank
        private String mode = "random";

        public long getDelayMinMs() {
            return delayMinMs;
        }

        public void setDelayMinMs(long delayMinMs) {
            this.delayMinMs = delayMinMs;
        }

        public long getDelayMaxMs() {
            return delayMaxMs;
        }

        public void setDelayMaxMs(long delayMaxMs) {
            this.delayMaxMs = delayMaxMs;
        }

        public String getMode() {
            return mode;
        }

        public void setMode(String mode) {
            this.mode = mode;
        }
    }
}
