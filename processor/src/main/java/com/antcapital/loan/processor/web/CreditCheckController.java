package com.antcapital.loan.processor.web;

import com.antcapital.loan.processor.service.CreditCheckResult;
import com.antcapital.loan.processor.service.CreditCheckService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CreditCheckController {

    private final CreditCheckService creditCheckService;

    public CreditCheckController(CreditCheckService creditCheckService) {
        this.creditCheckService = creditCheckService;
    }

    @PostMapping("/credit-check")
    public CreditCheckResult creditCheck() {
        return creditCheckService.runCreditCheck();
    }
}
