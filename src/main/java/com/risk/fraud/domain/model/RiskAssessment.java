package com.risk.fraud.domain.model;

import java.util.List;

public record RiskAssessment(String transactionId, String accountId, int score, Decision decision,
                              List<RuleOutcome> outcomes) {
}
