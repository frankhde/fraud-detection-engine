package com.risk.fraud.application.port.in;

import com.risk.fraud.domain.model.RiskAssessment;

import java.util.List;

public interface GetAssessmentHistoryUseCase {

    List<RiskAssessment> historyFor(String accountId);
}
