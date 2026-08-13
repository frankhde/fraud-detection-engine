package com.risk.fraud.domain.rule;

import com.risk.fraud.domain.model.RiskRuleConfig;
import com.risk.fraud.domain.model.RuleOutcome;
import com.risk.fraud.domain.model.TransactionInput;
import com.risk.fraud.domain.service.AccountActivity;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

@Component
public class ImpossibleTravelRule implements Rule {

    @Override
    public RuleOutcome evaluate(TransactionInput transaction, AccountActivity activity, RiskRuleConfig config) {
        Optional<String> lastCountry = activity.lastCountryCode();
        Optional<java.time.Instant> lastAt = activity.lastTransactionAt();

        if (lastCountry.isEmpty() || lastAt.isEmpty()) {
            return new RuleOutcome("impossible_travel", false, 0, null);
        }
        if (lastCountry.get().equals(transaction.countryCode())) {
            return new RuleOutcome("impossible_travel", false, 0, null);
        }

        Duration since = Duration.between(lastAt.get(), transaction.occurredAt());
        if (since.toMinutes() < config.impossibleTravelMinMinutes()) {
            return new RuleOutcome("impossible_travel", true, config.impossibleTravelScore(),
                    "country changed from " + lastCountry.get() + " to " + transaction.countryCode()
                            + " within " + since.toMinutes() + " minutes");
        }
        return new RuleOutcome("impossible_travel", false, 0, null);
    }
}
