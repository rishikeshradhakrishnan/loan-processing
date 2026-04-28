package com.antcapital.loan.verification.listener;

import com.antcapital.loan.models.Application;
import com.antcapital.loan.models.ApplicationRepository;
import com.antcapital.loan.models.ApplicationStatus;
import com.antcapital.loan.models.LoanApplicationMessage;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Duration;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ApplicationsListenerTest {

    @Test
    void persistsApplicationWithStatusCC() {
        ApplicationRepository repo = mock(ApplicationRepository.class);
        @SuppressWarnings("unchecked")
        Supplier<Duration> delay = mock(Supplier.class);
        when(delay.get()).thenReturn(Duration.ZERO);

        ApplicationsListener listener = new ApplicationsListener(repo, delay);
        LoanApplicationMessage msg = new LoanApplicationMessage("app-42", "PERSONAL", 25000L, 7L);

        listener.onMessage(msg);

        ArgumentCaptor<Application> captor = ArgumentCaptor.forClass(Application.class);
        verify(repo).save(captor.capture());

        Application saved = captor.getValue();
        assertThat(saved.getApplicationId()).isEqualTo("app-42");
        assertThat(saved.getLoanType()).isEqualTo("PERSONAL");
        assertThat(saved.getAmount()).isEqualTo(25000L);
        assertThat(saved.getCustomerId()).isEqualTo(7L);
        assertThat(saved.getApplicationStatus()).isEqualTo(ApplicationStatus.CC);
    }
}
