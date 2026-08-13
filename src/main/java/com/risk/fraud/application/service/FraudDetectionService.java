package com.risk.fraud.application.service;

import com.risk.fraud.application.port.in.GetAssessmentHistoryUseCase;
import com.risk.fraud.application.port.in.ScoreTransactionCommand;
import com.risk.fraud.application.port.in.ScoreTransactionUseCase;
import com.risk.fraud.application.port.out.AccountActivityStorePort;
import com.risk.fraud.application.port.out.AssessmentAuditPort;
import com.risk.fraud.application.port.out.RuleConfigPort;
import com.risk.fraud.domain.model.RiskAssessment;
import com.risk.fraud.domain.model.TransactionInput;
import com.risk.fraud.domain.rule.Rule;
import com.risk.fraud.domain.service.AccountActivity;
import com.risk.fraud.domain.service.RiskEngine;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FraudDetectionService implements ScoreTransactionUseCase, GetAssessmentHistoryUseCase {

    private final AccountActivityStorePort accountActivityStorePort;
    private final RuleConfigPort ruleConfigPort;
    private final AssessmentAuditPort assessmentAuditPort;
    private final RiskEngine riskEngine;

    public FraudDetectionService(AccountActivityStorePort accountActivityStorePort,
                                  RuleConfigPort ruleConfigPort,
                                  AssessmentAuditPort assessmentAuditPort,
                                  List<Rule> rules) {
        this.accountActivityStorePort = accountActivityStorePort;
        this.ruleConfigPort = ruleConfigPort;
        this.assessmentAuditPort = assessmentAuditPort;
        this.riskEngine = new RiskEngine(rules);
    }

    @Override
    public RiskAssessment score(ScoreTransactionCommand command) {
        TransactionInput transaction = new TransactionInput(command.transactionId(), command.accountId(),
                command.amount(), command.currency(), command.countryCode(), command.deviceId(), command.occurredAt());

        AccountActivity activity = accountActivityStorePort.load(command.accountId());
        RiskAssessment assessment = riskEngine.assess(transaction, activity, ruleConfigPort.currentConfig());

        activity.recordTransaction(command.occurredAt(), command.countryCode(), command.deviceId());
        accountActivityStorePort.save(activity);
        assessmentAuditPort.record(assessment);

        return assessment;
    }

    @Override
    public List<RiskAssessment> historyFor(String accountId) {
        return assessmentAuditPort.historyFor(accountId);
    }
}
