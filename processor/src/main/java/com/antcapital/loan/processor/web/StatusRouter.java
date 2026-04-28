package com.antcapital.loan.processor.web;

import com.antcapital.loan.models.Application;
import com.antcapital.loan.models.ApplicationRepository;
import com.antcapital.loan.models.ApplicationStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/admin/applications")
public class StatusRouter {

    private static final Logger log = LoggerFactory.getLogger(StatusRouter.class);

    private final ApplicationRepository applicationRepository;

    public StatusRouter(ApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<String> deleteByStatus(@PathVariable("id") String id) {
        Optional<Application> found = applicationRepository.findById(id);
        if (!found.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        ApplicationStatus status = found.get().getApplicationStatus();
        switch (status) {
            case CC:
                applicationRepository.deleteById(id);
                log.info("Admin deleted CC application {}", id);
                return ResponseEntity.ok("deleted");
            case UW:
                log.warn("Admin refused to delete UW application {} - in flight", id);
                return ResponseEntity.status(409).body("application is underwriting; refuse to delete");
            default:
                throw new IllegalStateException("unknown status: " + status);
        }
    }
}
