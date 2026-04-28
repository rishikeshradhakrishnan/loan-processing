package com.antcapital.loan.queuereader.handler;

import org.junit.jupiter.api.Test;

class LoggingApprovalHandlerTest {

    @Test
    void acceptsAnyId() {
        LoggingApprovalHandler handler = new LoggingApprovalHandler();
        handler.accept("uuid-1");
        handler.accept("uuid-2");
    }
}
