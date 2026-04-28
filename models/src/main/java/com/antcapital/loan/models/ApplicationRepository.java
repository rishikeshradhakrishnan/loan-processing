package com.antcapital.loan.models;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, String> {

    List<Application> findByApplicationStatus(ApplicationStatus status);
}
