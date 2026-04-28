package com.antcapital.loan.queuereader.handler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LoggingApprovalHandler implements ApprovalHandler {

    private static final Logger log = LoggerFactory.getLogger(LoggingApprovalHandler.class);

    @Override
    public void accept(String applicationId) {
        log.info("approved by Ant Capital id={}", applicationId);
    }
}
