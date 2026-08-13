package com.risk.fraud.domain.rule;

import com.risk.fraud.domain.model.RiskRuleConfig;
import com.risk.fraud.domain.model.RuleOutcome;
import com.risk.fraud.domain.model.TransactionInput;
import com.risk.fraud.domain.service.AccountActivity;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class VelocityRule implements Rule {

    @Override
    public RuleOutcome evaluate(TransactionInput transaction, AccountActivity activity, RiskRuleConfig config) {
        Duration window = Duration.ofMinutes(config.velocityWindowMinutes());
        int count = activity.countTransactionsSince(transaction.occurredAt().minus(window));

        if (count >= config.velocityMaxTransactions()) {
            return new RuleOutcome("velocity", true, config.velocityScore(),
                    count + " transactions in the last " + config.velocityWindowMinutes() + " minutes");
        }
        return new RuleOutcome("velocity", false, 0, null);
    }
}
