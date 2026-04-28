package com.antcapital.loan.processor.service;

import com.antcapital.loan.models.Application;
import com.antcapital.loan.models.ApplicationRepository;
import com.antcapital.loan.models.ApplicationStatus;
import com.antcapital.loan.processor.policy.Approved;
import com.antcapital.loan.processor.policy.CreditDecision;
import com.antcapital.loan.processor.policy.CreditPolicy;
import com.antcapital.loan.processor.policy.NeedsReview;
import com.antcapital.loan.processor.policy.Rejected;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class CreditCheckService {

    private static final Logger log = LoggerFactory.getLogger(CreditCheckService.class);

    private final ApplicationRepository applicationRepository;
    private final CreditPolicy policy;

    public CreditCheckService(ApplicationRepository applicationRepository, CreditPolicy policy) {
        this.applicationRepository = applicationRepository;
        this.policy = policy;
    }

    public CreditCheckResult runCreditCheck() {
        List<Application> pending = applicationRepository.findByApplicationStatus(ApplicationStatus.CC);
        log.info("Credit check picked up {} pending application(s)", pending.size());

        Map<String, Application> byId = new HashMap<>();
        for (Application a : pending) {
            byId.put(a.getApplicationId(), a);
        }

        List<CreditDecision> decisions = pending.stream()
                .map(policy::evaluate)
                .collect(Collectors.toList());

        Map<Boolean, List<CreditDecision>> partitioned = decisions.stream()
                .collect(Collectors.partitioningBy(d -> d instanceof Approved));

        CreditCheckResult result = new CreditCheckResult();
        result.setTotal(pending.size());
        List<String> approvedIds = new ArrayList<>();

        for (CreditDecision d : partitioned.get(Boolean.TRUE)) {
            Approved a = (Approved) d;
            Application app = byId.get(a.getApplicationId());
            if (app == null) {
                continue;
            }
            app.setApplicationStatus(ApplicationStatus.UW);
            applicationRepository.save(app);
            approvedIds.add(a.getApplicationId());
            log.info("Approved application {} adjustedAmount={}", a.getApplicationId(), a.getAdjustedAmount());
        }
        result.setApproved(approvedIds.size());
        result.setApprovedIds(approvedIds);

        int rejected = 0;
        int needsReview = 0;
        for (CreditDecision d : partitioned.get(Boolean.FALSE)) {
            if (d instanceof Rejected) {
                Rejected r = (Rejected) d;
                applicationRepository.deleteById(r.getApplicationId());
                rejected++;
                log.info("Rejected application {} reason={}", r.getApplicationId(), r.getReason());
            } else if (d instanceof NeedsReview) {
                NeedsReview n = (NeedsReview) d;
                applicationRepository.deleteById(n.getApplicationId());
                needsReview++;
                log.warn("NeedsReview application {} reason={} - dropped without manual review queue", n.getApplicationId(), n.getReason());
            }
        }
        result.setRejected(rejected);
        result.setNeedsReview(needsReview);

        log.info("Credit check finished total={} approved={} rejected={} needsReview={}",
                result.getTotal(), result.getApproved(), result.getRejected(), result.getNeedsReview());
        return result;
    }
}
