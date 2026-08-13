package com.risk.fraud.domain.rule;

import com.risk.fraud.domain.model.RiskRuleConfig;
import com.risk.fraud.domain.model.RuleOutcome;
import com.risk.fraud.domain.model.TransactionInput;
import com.risk.fraud.domain.service.AccountActivity;
import org.springframework.stereotype.Component;

@Component
public class NewDeviceRule implements Rule {

    @Override
    public RuleOutcome evaluate(TransactionInput transaction, AccountActivity activity, RiskRuleConfig config) {
        if (!activity.isKnownDevice(transaction.deviceId())) {
            return new RuleOutcome("new_device", true, config.newDeviceScore(),
                    "device " + transaction.deviceId() + " not previously seen for this account");
        }
        return new RuleOutcome("new_device", false, 0, null);
    }
}
