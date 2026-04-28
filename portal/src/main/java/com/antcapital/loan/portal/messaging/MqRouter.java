package com.antcapital.loan.portal.messaging;

import com.antcapital.loan.models.LoanApplicationMessage;
import com.antcapital.loan.portal.config.PortalProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.function.Predicate;

@Component
public class MqRouter {

    private static final Logger log = LoggerFactory.getLogger(MqRouter.class);

    static final String ROUTING_HEADER = "x-routing-window";
    static final String EXTERNAL = "external";
    static final String INTERNAL = "internal";

    private final RabbitTemplate rabbitTemplate;
    private final Predicate<LocalTime> externalRoutingPredicate;
    private final PortalProperties properties;

    public MqRouter(RabbitTemplate rabbitTemplate,
                    @Qualifier("externalRoutingPredicate") Predicate<LocalTime> externalRoutingPredicate,
                    PortalProperties properties) {
        this.rabbitTemplate = rabbitTemplate;
        this.externalRoutingPredicate = externalRoutingPredicate;
        this.properties = properties;
    }

    public void publishApplication(LoanApplicationMessage msg) {
        final String window = externalRoutingPredicate.test(LocalTime.now()) ? EXTERNAL : INTERNAL;
        final String queue = properties.getRabbit().getApplicationsQueue();

        rabbitTemplate.convertAndSend(queue, msg, new MessagePostProcessor() {
            @Override
            public Message postProcessMessage(Message message) throws AmqpException {
                message.getMessageProperties().setHeader(ROUTING_HEADER, window);
                return message;
            }
        });

        log.info("Published application {} to queue={} window={}",
                msg.getApplicationId(), queue, window);
    }
}
