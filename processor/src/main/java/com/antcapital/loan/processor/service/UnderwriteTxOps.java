package com.antcapital.loan.processor.service;

import com.antcapital.loan.models.ApplicationRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class UnderwriteTxOps {

    private final ApplicationRepository applicationRepository;

    public UnderwriteTxOps(ApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    @Transactional
    public void deleteAll(List<String> applicationIds) {
        for (String id : applicationIds) {
            applicationRepository.deleteById(id);
        }
    }
}
