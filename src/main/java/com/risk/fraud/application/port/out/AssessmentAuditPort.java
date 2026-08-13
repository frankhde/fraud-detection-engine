package com.risk.fraud.application.port.out;

import com.risk.fraud.domain.model.RiskAssessment;

import java.util.List;

public interface AssessmentAuditPort {

    void record(RiskAssessment assessment);

    List<RiskAssessment> historyFor(String accountId);
}
