package com.antcapital.loan.verification.config;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;

class DelayConfigTest {

    private final DelayConfig delayConfig = new DelayConfig();

    @Test
    void fixedModeReturnsMidpoint() {
        VerificationProperties props = new VerificationProperties();
        props.getVerification().setDelayMinMs(200);
        props.getVerification().setDelayMaxMs(800);
        props.getVerification().setMode("fixed");

        Supplier<Duration> supplier = delayConfig.verificationDelay(props);

        assertThat(supplier.get()).isEqualTo(Duration.ofMillis(500));
        assertThat(supplier.get()).isEqualTo(Duration.ofMillis(500));
    }

    @Test
    void randomModeStaysWithinRange() {
        VerificationProperties props = new VerificationProperties();
        props.getVerification().setDelayMinMs(50);
        props.getVerification().setDelayMaxMs(150);
        props.getVerification().setMode("random");

        Supplier<Duration> supplier = delayConfig.verificationDelay(props);

        for (int i = 0; i < 100; i++) {
            long ms = supplier.get().toMillis();
            assertThat(ms).isBetween(50L, 150L);
        }
    }
}
