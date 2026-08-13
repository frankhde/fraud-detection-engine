package com.risk.fraud.infrastructure.adapter.out.persistence;

import com.risk.fraud.domain.model.Decision;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "risk_assessments")
public class AssessmentEntity {

    @Id
    @Column(name = "transaction_id")
    private String transactionId;

    @Column(name = "account_id", nullable = false)
    private String accountId;

    @Column(nullable = false)
    private int score;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Decision decision;

    @Column(name = "outcomes_json", nullable = false, columnDefinition = "TEXT")
    private String outcomesJson;

    @Column(name = "assessed_at", nullable = false)
    private Instant assessedAt;

    protected AssessmentEntity() {
    }

    public AssessmentEntity(String transactionId, String accountId, int score, Decision decision,
                             String outcomesJson, Instant assessedAt) {
        this.transactionId = transactionId;
        this.accountId = accountId;
        this.score = score;
        this.decision = decision;
        this.outcomesJson = outcomesJson;
        this.assessedAt = assessedAt;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getAccountId() {
        return accountId;
    }

    public int getScore() {
        return score;
    }

    public Decision getDecision() {
        return decision;
    }

    public String getOutcomesJson() {
        return outcomesJson;
    }

    public Instant getAssessedAt() {
        return assessedAt;
    }
}
