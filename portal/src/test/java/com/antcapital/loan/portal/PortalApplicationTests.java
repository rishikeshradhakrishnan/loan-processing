package com.antcapital.loan.portal;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "app.rest.base-url=http://localhost:8081",
        "app.rest.timeout-seconds=5",
        "app.rabbit.applications-queue=applications.queue",
        "app.external-mq.windows=",
        "spring.rabbitmq.host=localhost"
})
class PortalApplicationTests {

    @MockBean
    private ConnectionFactory connectionFactory;

    @MockBean
    private RabbitTemplate rabbitTemplate;

    @Test
    void contextLoads() {
    }
}
