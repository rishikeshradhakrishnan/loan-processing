package com.antcapital.loan.processor.service;

import com.antcapital.loan.models.Application;
import com.antcapital.loan.models.ApplicationRepository;
import com.antcapital.loan.models.ApplicationStatus;
import com.antcapital.loan.processor.config.ProcessorProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

@Service
public class UnderwriteService {

    private static final Logger log = LoggerFactory.getLogger(UnderwriteService.class);
    private static final long PUBLISH_TIMEOUT_SECONDS = 30L;

    private final ApplicationRepository applicationRepository;
    private final RabbitTemplate rabbitTemplate;
    private final ProcessorProperties properties;
    private final ThreadPoolTaskExecutor publishExecutor;
    private final UnderwriteTxOps txOps;

    public UnderwriteService(ApplicationRepository applicationRepository,
                             RabbitTemplate rabbitTemplate,
                             ProcessorProperties properties,
                             ThreadPoolTaskExecutor publishExecutor,
                             UnderwriteTxOps txOps) {
        this.applicationRepository = applicationRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.properties = properties;
        this.publishExecutor = publishExecutor;
        this.txOps = txOps;
    }

    public UnderwriteResult runUnderwrite() throws InterruptedException, TimeoutException {
        List<Application> approved = applicationRepository.findByApplicationStatus(ApplicationStatus.UW);
        log.info("Underwrite picked up {} approved application(s)", approved.size());

        String queue = properties.getRabbit().getApprovedQueue();

        List<CompletableFuture<String>> futures = approved.stream()
                .map(app -> CompletableFuture.supplyAsync(() -> {
                    String id = app.getApplicationId();
                    rabbitTemplate.convertAndSend(queue, id);
                    log.info("Published application {} to queue {}", id, queue);
                    return id;
                }, publishExecutor))
                .collect(Collectors.toList());

        try {
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                    .get(PUBLISH_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (java.util.concurrent.ExecutionException e) {
            throw new IllegalStateException("Failed publishing approved applications", e.getCause());
        }

        List<String> published = new ArrayList<>();
        for (CompletableFuture<String> f : futures) {
            published.add(f.getNow(null));
        }
        txOps.deleteAll(published);

        log.info("Underwrite finished published={}", published.size());
        return new UnderwriteResult(published.size());
    }
}
