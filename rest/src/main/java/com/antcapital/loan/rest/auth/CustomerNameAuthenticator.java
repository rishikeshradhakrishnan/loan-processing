package com.antcapital.loan.rest.auth;

import com.antcapital.loan.models.Customer;
import com.antcapital.loan.models.CustomerRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class CustomerNameAuthenticator implements Authenticator {

    private final CustomerRepository customerRepository;

    public CustomerNameAuthenticator(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public Optional<Customer> authenticate(String name, String passcode) {
        if (!isPasscodeAcceptable(passcode)) {
            return Optional.empty();
        }
        return customerRepository.findByName(name);
    }
}
