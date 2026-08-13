package com.risk.fraud.infrastructure.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssessmentJpaRepository extends JpaRepository<AssessmentEntity, String> {

    List<AssessmentEntity> findByAccountIdOrderByAssessedAtDesc(String accountId);
}
