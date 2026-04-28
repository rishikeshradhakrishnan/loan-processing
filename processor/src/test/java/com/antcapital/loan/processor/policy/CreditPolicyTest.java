package com.antcapital.loan.processor.policy;

import com.antcapital.loan.models.Application;
import com.antcapital.loan.models.ApplicationStatus;
import com.antcapital.loan.models.Customer;
import com.antcapital.loan.models.CustomerRepository;
import com.antcapital.loan.processor.config.ProcessorProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreditPolicyTest {

    @Mock
    private CustomerRepository customerRepository;

    private ProcessorProperties properties;
    private CreditPolicy policy;

    @BeforeEach
    void setUp() {
        properties = new ProcessorProperties();
        properties.getCredit().setFicoCutoff(650);
        properties.getCredit().setPlatinumBonusPct(new BigDecimal("5"));
        policy = new CreditPolicy(customerRepository, properties);
    }

    @Test
    void missingCustomerYieldsNeedsReview() {
        when(customerRepository.findById(42L)).thenReturn(Optional.empty());

        CreditDecision d = policy.evaluate(application(42L, 10000L));

        assertThat(d).isInstanceOf(NeedsReview.class);
        assertThat(((NeedsReview) d).getReason()).isEqualTo("customer not found");
    }

    @Test
    void scoreBelowCutoffYieldsRejected() {
        when(customerRepository.findById(7L)).thenReturn(Optional.of(customer(7L, "Silver", 600L)));

        CreditDecision d = policy.evaluate(application(7L, 10000L));

        assertThat(d).isInstanceOf(Rejected.class);
        assertThat(((Rejected) d).getReason()).isEqualTo("score below cutoff");
    }

    @Test
    void platinumAboveCutoffGetsBonusAdjustedAmount() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer(1L, "Platinum", 798L)));

        CreditDecision d = policy.evaluate(application(1L, 10000L));

        assertThat(d).isInstanceOf(Approved.class);
        assertThat(((Approved) d).getAdjustedAmount()).isEqualByComparingTo(new BigDecimal("10500.00"));
    }

    @Test
    void nonPlatinumAboveCutoffKeepsOriginalAmount() {
        when(customerRepository.findById(11L)).thenReturn(Optional.of(customer(11L, "Gold", 778L)));

        CreditDecision d = policy.evaluate(application(11L, 10000L));

        assertThat(d).isInstanceOf(Approved.class);
        assertThat(((Approved) d).getAdjustedAmount()).isEqualByComparingTo(new BigDecimal("10000"));
    }

    private Application application(Long customerId, Long amount) {
        return new Application("app-" + customerId, "personal", amount, customerId, ApplicationStatus.CC);
    }

    private Customer customer(Long id, String level, Long score) {
        return new Customer(id, "Customer " + id, "addr", "tel", level, "x@y.com", score);
    }
}
