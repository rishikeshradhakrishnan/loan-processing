package com.antcapital.loan.processor.web;

import com.antcapital.loan.processor.service.UnderwriteResult;
import com.antcapital.loan.processor.service.UnderwriteService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.TimeoutException;

@RestController
public class UnderwriteController {

    private final UnderwriteService underwriteService;

    public UnderwriteController(UnderwriteService underwriteService) {
        this.underwriteService = underwriteService;
    }

    @PostMapping("/underwrite")
    public UnderwriteResult underwrite() throws InterruptedException, TimeoutException {
        return underwriteService.runUnderwrite();
    }
}
