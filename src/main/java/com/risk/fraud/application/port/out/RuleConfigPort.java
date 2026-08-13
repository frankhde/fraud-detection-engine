package com.risk.fraud.application.port.out;

import com.risk.fraud.domain.model.RiskRuleConfig;

public interface RuleConfigPort {

    RiskRuleConfig currentConfig();
}
