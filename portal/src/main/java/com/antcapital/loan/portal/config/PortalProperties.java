package com.antcapital.loan.portal.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

@Validated
@ConfigurationProperties(prefix = "app")
public class PortalProperties {

    @Valid
    @NotNull
    private Rest rest = new Rest();

    @Valid
    @NotNull
    private Rabbit rabbit = new Rabbit();

    @Valid
    @NotNull
    private ExternalMq externalMq = new ExternalMq();

    public Rest getRest() {
        return rest;
    }

    public void setRest(Rest rest) {
        this.rest = rest;
    }

    public Rabbit getRabbit() {
        return rabbit;
    }

    public void setRabbit(Rabbit rabbit) {
        this.rabbit = rabbit;
    }

    public ExternalMq getExternalMq() {
        return externalMq;
    }

    public void setExternalMq(ExternalMq externalMq) {
        this.externalMq = externalMq;
    }

    public static class Rest {

        @NotBlank
        private String baseUrl;

        @Min(1)
        private int timeoutSeconds = 5;

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public int getTimeoutSeconds() {
            return timeoutSeconds;
        }

        public void setTimeoutSeconds(int timeoutSeconds) {
            this.timeoutSeconds = timeoutSeconds;
        }
    }

    public static class Rabbit {

        @NotBlank
        private String applicationsQueue;

        public String getApplicationsQueue() {
            return applicationsQueue;
        }

        public void setApplicationsQueue(String applicationsQueue) {
            this.applicationsQueue = applicationsQueue;
        }
    }

    public static class ExternalMq {

        private List<String> windows = new ArrayList<String>();

        public List<String> getWindows() {
            return windows;
        }

        public void setWindows(List<String> windows) {
            this.windows = windows;
        }
    }
}
