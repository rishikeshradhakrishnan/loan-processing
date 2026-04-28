package com.antcapital.loan.verification.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

@Configuration
public class DelayConfig {

    @Bean
    public Supplier<Duration> verificationDelay(VerificationProperties props) {
        final long min = props.getVerification().getDelayMinMs();
        final long max = props.getVerification().getDelayMaxMs();
        if ("fixed".equalsIgnoreCase(props.getVerification().getMode())) {
            final Duration fixed = Duration.ofMillis((min + max) / 2);
            return new Supplier<Duration>() {
                @Override
                public Duration get() {
                    return fixed;
                }
            };
        }
        return new Supplier<Duration>() {
            @Override
            public Duration get() {
                long picked = ThreadLocalRandom.current().nextLong(min, max + 1);
                return Duration.ofMillis(picked);
            }
        };
    }
}
