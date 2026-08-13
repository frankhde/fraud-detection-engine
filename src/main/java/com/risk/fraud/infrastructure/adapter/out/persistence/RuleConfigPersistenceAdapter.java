package com.risk.fraud.infrastructure.adapter.out.persistence;

import com.risk.fraud.application.port.out.RuleConfigPort;
import com.risk.fraud.domain.model.RiskRuleConfig;
import org.springframework.stereotype.Component;

@Component
public class RuleConfigPersistenceAdapter implements RuleConfigPort {

    private final RuleConfigJpaRepository repository;

    public RuleConfigPersistenceAdapter(RuleConfigJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public RiskRuleConfig currentConfig() {
        return repository.findById(1L)
                .map(e -> new RiskRuleConfig(e.getVelocityWindowMinutes(), e.getVelocityMaxTransactions(),
                        e.getVelocityScore(), e.getAmountThreshold(), e.getAmountScore(),
                        e.getImpossibleTravelMinMinutes(), e.getImpossibleTravelScore(), e.getNewDeviceScore(),
                        e.getReviewThreshold(), e.getDeclineThreshold()))
                .orElseGet(RiskRuleConfig::defaults);
    }
}
