package com.risk.fraud.application.service;

import com.risk.fraud.application.port.in.ScoreTransactionCommand;
import com.risk.fraud.application.port.out.AccountActivityStorePort;
import com.risk.fraud.application.port.out.AssessmentAuditPort;
import com.risk.fraud.application.port.out.RuleConfigPort;
import com.risk.fraud.domain.model.Decision;
import com.risk.fraud.domain.model.RiskAssessment;
import com.risk.fraud.domain.model.RiskRuleConfig;
import com.risk.fraud.domain.rule.AmountThresholdRule;
import com.risk.fraud.domain.service.AccountActivity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FraudDetectionServiceTest {

    @Mock
    private AccountActivityStorePort accountActivityStorePort;
    @Mock
    private RuleConfigPort ruleConfigPort;
    @Mock
    private AssessmentAuditPort assessmentAuditPort;

    private FraudDetectionService service;

    @BeforeEach
    void setUp() {
        when(accountActivityStorePort.load("acc-1")).thenReturn(AccountActivity.empty("acc-1"));
        when(ruleConfigPort.currentConfig()).thenReturn(RiskRuleConfig.defaults());
        service = new FraudDetectionService(accountActivityStorePort, ruleConfigPort, assessmentAuditPort,
                List.of(new AmountThresholdRule()));
    }

    @Test
    void scoresPersistsActivityAndAuditsTheDecision() {
        ScoreTransactionCommand command = new ScoreTransactionCommand("tx-1", "acc-1", new BigDecimal("5000.00"),
                "EUR", "ES", "device-1", Instant.now());

        RiskAssessment assessment = service.score(command);

        assertThat(assessment.decision()).isEqualTo(Decision.APPROVE);
        assertThat(assessment.outcomes()).anyMatch(o -> o.ruleName().equals("amount_threshold") && o.triggered());
        verify(accountActivityStorePort).save(any(AccountActivity.class));
        verify(assessmentAuditPort).record(assessment);
    }
}
