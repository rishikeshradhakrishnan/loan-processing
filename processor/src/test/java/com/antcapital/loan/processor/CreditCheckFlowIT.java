package com.antcapital.loan.processor;

import com.antcapital.loan.models.Application;
import com.antcapital.loan.models.ApplicationRepository;
import com.antcapital.loan.models.ApplicationStatus;
import com.antcapital.loan.processor.service.CreditCheckResult;
import com.antcapital.loan.processor.service.UnderwriteResult;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.MountableFile;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueInformation;

@Tag("integration")
@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CreditCheckFlowIT {

    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
            .withDatabaseName("loan")
            .withUsername("root")
            .withPassword("welcome1")
            .withCopyFileToContainer(MountableFile.forClasspathResource("schema-test.sql"),
                    "/docker-entrypoint-initdb.d/schema.sql");

    @Container
    static RabbitMQContainer rabbit = new RabbitMQContainer("rabbitmq:3-management");

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> mysql.getJdbcUrl()
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "com.mysql.cj.jdbc.Driver");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
        registry.add("spring.rabbitmq.host", rabbit::getHost);
        registry.add("spring.rabbitmq.port", rabbit::getAmqpPort);
        registry.add("spring.rabbitmq.username", rabbit::getAdminUsername);
        registry.add("spring.rabbitmq.password", rabbit::getAdminPassword);
    }

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private RabbitAdmin rabbitAdmin;

    @Autowired
    private Queue approvedQueue;

    @Test
    void creditCheckPromotesApprovedAndUnderwritePublishes() {
        String approvedId = UUID.randomUUID().toString();
        String rejectedId = UUID.randomUUID().toString();
        applicationRepository.save(new Application(approvedId, "personal", 10000L, 1L, ApplicationStatus.CC));
        applicationRepository.save(new Application(rejectedId, "personal", 5000L, 91L, ApplicationStatus.CC));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<CreditCheckResult> ccResponse = restTemplate
                .postForEntity("/credit-check", new HttpEntity<>(headers), CreditCheckResult.class);
        assertThat(ccResponse.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(ccResponse.getBody()).isNotNull();
        assertThat(ccResponse.getBody().getApproved()).isEqualTo(1);
        assertThat(ccResponse.getBody().getRejected()).isEqualTo(1);

        Optional<Application> promoted = applicationRepository.findById(approvedId);
        assertThat(promoted).isPresent();
        assertThat(promoted.get().getApplicationStatus()).isEqualTo(ApplicationStatus.UW);
        assertThat(applicationRepository.findById(rejectedId)).isNotPresent();

        ResponseEntity<UnderwriteResult> uwResponse = restTemplate
                .postForEntity("/underwrite", new HttpEntity<>(headers), UnderwriteResult.class);
        assertThat(uwResponse.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(uwResponse.getBody()).isNotNull();
        assertThat(uwResponse.getBody().getPublished()).isEqualTo(1);

        assertThat(applicationRepository.findById(approvedId)).isNotPresent();

        QueueInformation info = null;
        for (int i = 0; i < 20; i++) {
            info = rabbitAdmin.getQueueInfo(approvedQueue.getName());
            if (info != null && info.getMessageCount() >= 1) {
                break;
            }
            try {
                Thread.sleep(500L);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        assertThat(info).isNotNull();
        assertThat(info.getMessageCount()).isGreaterThanOrEqualTo(1);
    }
}
