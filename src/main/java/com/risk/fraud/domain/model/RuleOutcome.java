package com.risk.fraud.domain.model;

public record RuleOutcome(String ruleName, boolean triggered, int contributedScore, String reason) {
}
