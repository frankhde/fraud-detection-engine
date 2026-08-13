package com.risk.fraud.domain.service;

import com.risk.fraud.domain.model.*;
import com.risk.fraud.domain.rule.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RiskEngineTest {

    private final RiskRuleConfig config = RiskRuleConfig.defaults();
    private final RiskEngine engine = new RiskEngine(
            List.of(new VelocityRule(), new AmountThresholdRule(), new ImpossibleTravelRule(), new NewDeviceRule()));

    @Test
    void approvesOrdinaryTransaction() {
        AccountActivity activity = AccountActivity.empty("acc-1");
        activity.recordTransaction(Instant.now().minusSeconds(3600), "ES", "device-1");

        TransactionInput tx = new TransactionInput("tx-1", "acc-1", new BigDecimal("50.00"), "EUR",
                "ES", "device-1", Instant.now());

        RiskAssessment assessment = engine.assess(tx, activity, config);

        assertThat(assessment.decision()).isEqualTo(Decision.APPROVE);
        assertThat(assessment.outcomes()).allMatch(o -> !o.triggered());
    }

    @Test
    void declinesWhenAmountExceedsThresholdAndDeviceIsNew() {
        AccountActivity activity = AccountActivity.empty("acc-1");

        TransactionInput tx = new TransactionInput("tx-1", "acc-1", new BigDecimal("5000.00"), "EUR",
                "ES", "device-new", Instant.now());

        RiskAssessment assessment = engine.assess(tx, activity, config);

        assertThat(assessment.outcomes()).anyMatch(o -> o.ruleName().equals("amount_threshold") && o.triggered());
        assertThat(assessment.outcomes()).anyMatch(o -> o.ruleName().equals("new_device") && o.triggered());
        assertThat(assessment.score()).isGreaterThanOrEqualTo(config.reviewThreshold());
    }

    @Test
    void flagsImpossibleTravel() {
        AccountActivity activity = AccountActivity.empty("acc-1");
        Instant lastTx = Instant.now().minusSeconds(300);
        activity.recordTransaction(lastTx, "ES", "device-1");

        TransactionInput tx = new TransactionInput("tx-2", "acc-1", new BigDecimal("30.00"), "EUR",
                "US", "device-1", lastTx.plusSeconds(300));

        RiskAssessment assessment = engine.assess(tx, activity, config);

        assertThat(assessment.outcomes()).anyMatch(o -> o.ruleName().equals("impossible_travel") && o.triggered());
    }

    @Test
    void flagsVelocityWhenTooManyTransactionsInWindow() {
        AccountActivity activity = AccountActivity.empty("acc-1");
        Instant now = Instant.now();
        activity.recordTransaction(now.minusSeconds(60), "ES", "device-1");
        activity.recordTransaction(now.minusSeconds(120), "ES", "device-1");
        activity.recordTransaction(now.minusSeconds(180), "ES", "device-1");

        TransactionInput tx = new TransactionInput("tx-4", "acc-1", new BigDecimal("10.00"), "EUR",
                "ES", "device-1", now);

        RiskAssessment assessment = engine.assess(tx, activity, config);

        assertThat(assessment.outcomes()).anyMatch(o -> o.ruleName().equals("velocity") && o.triggered());
    }
}
