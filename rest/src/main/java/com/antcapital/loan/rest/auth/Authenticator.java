package com.antcapital.loan.rest.auth;

import com.antcapital.loan.models.Customer;

import java.util.Optional;

public interface Authenticator {

    Optional<Customer> authenticate(String name, String passcode);

    default boolean isPasscodeAcceptable(String supplied) {
        return supplied != null && !supplied.trim().isEmpty();
    }
}
