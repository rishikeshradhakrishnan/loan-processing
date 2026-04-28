package com.antcapital.loan.queuereader.listener;

import com.antcapital.loan.queuereader.handler.ApprovalHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ApprovedListener {

    private final ApprovalHandler handler;

    public ApprovedListener(ApprovalHandler handler) {
        this.handler = handler;
    }

    @RabbitListener(queues = "${app.rabbit.approved-queue}")
    public void onMessage(String applicationId) {
        handler.accept(applicationId);
    }
}
