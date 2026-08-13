package com.risk.fraud.infrastructure.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RuleConfigJpaRepository extends JpaRepository<RuleConfigEntity, Long> {
}
