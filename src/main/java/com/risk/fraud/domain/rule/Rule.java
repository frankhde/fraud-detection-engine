package com.risk.fraud.domain.rule;

import com.risk.fraud.domain.model.RiskRuleConfig;
import com.risk.fraud.domain.model.RuleOutcome;
import com.risk.fraud.domain.model.TransactionInput;
import com.risk.fraud.domain.service.AccountActivity;

public interface Rule {

    RuleOutcome evaluate(TransactionInput transaction, AccountActivity activity, RiskRuleConfig config);
}
