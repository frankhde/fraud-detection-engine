package com.risk.fraud.domain.service;

import com.risk.fraud.domain.model.*;
import com.risk.fraud.domain.rule.Rule;

import java.util.List;

public final class RiskEngine {

    private final List<Rule> rules;

    public RiskEngine(List<Rule> rules) {
        this.rules = rules;
    }

    public RiskAssessment assess(TransactionInput transaction, AccountActivity activity, RiskRuleConfig config) {
        List<RuleOutcome> outcomes = rules.stream()
                .map(rule -> rule.evaluate(transaction, activity, config))
                .toList();

        int score = Math.min(100, outcomes.stream()
                .filter(RuleOutcome::triggered)
                .mapToInt(RuleOutcome::contributedScore)
                .sum());

        Decision decision;
        if (score >= config.declineThreshold()) {
            decision = Decision.DECLINE;
        } else if (score >= config.reviewThreshold()) {
            decision = Decision.REVIEW;
        } else {
            decision = Decision.APPROVE;
        }

        return new RiskAssessment(transaction.transactionId(), transaction.accountId(), score, decision, outcomes);
    }
}
