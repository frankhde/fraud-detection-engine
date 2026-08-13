package com.risk.fraud.infrastructure.adapter.out.persistence;

import com.risk.fraud.application.port.out.AssessmentAuditPort;
import com.risk.fraud.domain.model.Decision;
import com.risk.fraud.domain.model.RiskAssessment;
import com.risk.fraud.domain.model.RuleOutcome;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class AssessmentAuditAdapter implements AssessmentAuditPort {

    private final AssessmentJpaRepository repository;
    private final ObjectMapper objectMapper;

    public AssessmentAuditAdapter(AssessmentJpaRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void record(RiskAssessment assessment) {
        try {
            String json = objectMapper.writeValueAsString(assessment.outcomes());
            repository.save(new AssessmentEntity(assessment.transactionId(), assessment.accountId(),
                    assessment.score(), assessment.decision(), json, Instant.now()));
        } catch (Exception e) {
            throw new IllegalStateException("Failed to persist risk assessment", e);
        }
    }

    @Override
    public List<RiskAssessment> historyFor(String accountId) {
        return repository.findByAccountIdOrderByAssessedAtDesc(accountId).stream()
                .map(this::toDomain)
                .toList();
    }

    private RiskAssessment toDomain(AssessmentEntity entity) {
        try {
            RuleOutcome[] outcomes = objectMapper.readValue(entity.getOutcomesJson(), RuleOutcome[].class);
            return new RiskAssessment(entity.getTransactionId(), entity.getAccountId(), entity.getScore(),
                    entity.getDecision(), List.of(outcomes));
        } catch (Exception e) {
            throw new IllegalStateException("Failed to read risk assessment", e);
        }
    }
}
