package com.antcapital.loan.rest.auth;

import com.antcapital.loan.models.Customer;
import com.antcapital.loan.models.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CustomerNameAuthenticatorTest {

    private CustomerRepository customerRepository;
    private CustomerNameAuthenticator authenticator;

    @BeforeEach
    void setUp() {
        customerRepository = mock(CustomerRepository.class);
        authenticator = new CustomerNameAuthenticator(customerRepository);
    }

    @Test
    void rejectsNullPasscode() {
        Optional<Customer> result = authenticator.authenticate("Alice", null);
        assertThat(result).isEmpty();
        verify(customerRepository, never()).findByName(eq("Alice"));
    }

    @Test
    void rejectsBlankPasscode() {
        Optional<Customer> result = authenticator.authenticate("Alice", "   ");
        assertThat(result).isEmpty();
        verify(customerRepository, never()).findByName(eq("Alice"));
    }

    @Test
    void returnsCustomerWhenFound() {
        Customer alice = new Customer(1L, "Alice", "1 Main", "555-0100", "GOLD", "alice@example.com", 720L);
        when(customerRepository.findByName("Alice")).thenReturn(Optional.of(alice));

        Optional<Customer> result = authenticator.authenticate("Alice", "anything");

        assertThat(result).contains(alice);
    }

    @Test
    void returnsEmptyWhenNameUnknown() {
        when(customerRepository.findByName("Ghost")).thenReturn(Optional.empty());

        Optional<Customer> result = authenticator.authenticate("Ghost", "anything");

        assertThat(result).isEmpty();
    }

    @Test
    void passcodeAcceptableHelper() {
        assertThat(authenticator.isPasscodeAcceptable(null)).isFalse();
        assertThat(authenticator.isPasscodeAcceptable("")).isFalse();
        assertThat(authenticator.isPasscodeAcceptable("   ")).isFalse();
        assertThat(authenticator.isPasscodeAcceptable("x")).isTrue();
    }
}
