package com.antcapital.loan.queuereader.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    private final QueueReaderProperties properties;

    public RabbitConfig(QueueReaderProperties properties) {
        this.properties = properties;
    }

    @Bean
    public Queue approvedQueue() {
        return QueueBuilder.durable(properties.getRabbit().getApprovedQueue()).build();
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
