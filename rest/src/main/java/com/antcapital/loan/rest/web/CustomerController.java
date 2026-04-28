package com.antcapital.loan.rest.web;

import com.antcapital.loan.models.Customer;
import com.antcapital.loan.models.CustomerRepository;
import com.antcapital.loan.rest.auth.Authenticator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class CustomerController {

    private static final Logger log = LoggerFactory.getLogger(CustomerController.class);

    private final Authenticator authenticator;
    private final CustomerRepository customerRepository;

    public CustomerController(Authenticator authenticator, CustomerRepository customerRepository) {
        this.authenticator = authenticator;
        this.customerRepository = customerRepository;
    }

    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<?> login(@RequestParam("name") String name,
                                   @RequestParam("passcode") String passcode) {
        Optional<Customer> result = authenticator.authenticate(name, passcode);
        if (!result.isPresent()) {
            log.info("login rejected for name={}", name);
            return ResponseEntity.status(401).body(Collections.singletonMap("error", "invalid"));
        }
        log.info("login accepted for name={}", name);
        return ResponseEntity.ok(CustomerDto.from(result.get()));
    }

    @GetMapping("/customers")
    public ResponseEntity<CustomerDto> findByName(@RequestParam("name") String name) {
        Optional<Customer> result = customerRepository.findByName(name);
        if (!result.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(CustomerDto.from(result.get()));
    }
}
