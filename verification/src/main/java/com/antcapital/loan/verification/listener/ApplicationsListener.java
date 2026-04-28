package com.antcapital.loan.verification.listener;

import com.antcapital.loan.models.Application;
import com.antcapital.loan.models.ApplicationRepository;
import com.antcapital.loan.models.ApplicationStatus;
import com.antcapital.loan.models.LoanApplicationMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.function.Supplier;

@Component
public class ApplicationsListener {

    private static final Logger log = LoggerFactory.getLogger(ApplicationsListener.class);

    private final ApplicationRepository applicationRepository;
    private final Supplier<Duration> verificationDelay;

    public ApplicationsListener(ApplicationRepository applicationRepository,
                                Supplier<Duration> verificationDelay) {
        this.applicationRepository = applicationRepository;
        this.verificationDelay = verificationDelay;
    }

    @Transactional
    @RabbitListener(queues = "${app.rabbit.applications-queue}")
    public void onMessage(LoanApplicationMessage msg) {
        log.info("received application applicationId={} loanType={} amount={} customerId={}",
                msg.getApplicationId(), msg.getLoanType(), msg.getAmount(), msg.getCustomerId());

        Duration delay = verificationDelay.get();
        try {
            Thread.sleep(delay.toMillis());
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("verification interrupted for " + msg.getApplicationId(), ie);
        }

        Application app = new Application(
                msg.getApplicationId(),
                msg.getLoanType(),
                msg.getAmount(),
                msg.getCustomerId(),
                ApplicationStatus.CC);
        applicationRepository.save(app);

        log.info("verified applicationId={} status=CC delayMs={}",
                msg.getApplicationId(), delay.toMillis());
    }
}
