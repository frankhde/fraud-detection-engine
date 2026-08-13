package com.risk.fraud.domain.rule;

import com.risk.fraud.domain.model.RiskRuleConfig;
import com.risk.fraud.domain.model.RuleOutcome;
import com.risk.fraud.domain.model.TransactionInput;
import com.risk.fraud.domain.service.AccountActivity;
import org.springframework.stereotype.Component;

@Component
public class AmountThresholdRule implements Rule {

    @Override
    public RuleOutcome evaluate(TransactionInput transaction, AccountActivity activity, RiskRuleConfig config) {
        if (transaction.amount().compareTo(config.amountThreshold()) > 0) {
            return new RuleOutcome("amount_threshold", true, config.amountScore(),
                    "amount " + transaction.amount() + " exceeds threshold " + config.amountThreshold());
        }
        return new RuleOutcome("amount_threshold", false, 0, null);
    }
}
