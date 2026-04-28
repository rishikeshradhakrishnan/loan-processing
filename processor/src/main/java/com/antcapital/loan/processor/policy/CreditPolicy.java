package com.antcapital.loan.processor.policy;

import com.antcapital.loan.models.Application;
import com.antcapital.loan.models.Customer;
import com.antcapital.loan.models.CustomerRepository;
import com.antcapital.loan.processor.config.ProcessorProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@Component
public class CreditPolicy {

    private static final String PLATINUM = "Platinum";

    private final CustomerRepository customerRepository;
    private final ProcessorProperties properties;

    public CreditPolicy(CustomerRepository customerRepository, ProcessorProperties properties) {
        this.customerRepository = customerRepository;
        this.properties = properties;
    }

    public CreditDecision evaluate(Application application) {
        Optional<Customer> customer = customerRepository.findById(application.getCustomerId());
        if (!customer.isPresent()) {
            return new NeedsReview(application.getApplicationId(), "customer not found");
        }

        Customer c = customer.get();
        Long score = c.getCreditScore();
        int cutoff = properties.getCredit().getFicoCutoff();
        if (score == null || score < cutoff) {
            return new Rejected(application.getApplicationId(), "score below cutoff");
        }

        BigDecimal base = BigDecimal.valueOf(application.getAmount());
        BigDecimal adjusted;
        if (PLATINUM.equals(c.getLevel())) {
            BigDecimal bonus = base
                    .multiply(properties.getCredit().getPlatinumBonusPct())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            adjusted = base.add(bonus);
        } else {
            adjusted = base;
        }

        return new Approved(application.getApplicationId(), adjusted);
    }
}
