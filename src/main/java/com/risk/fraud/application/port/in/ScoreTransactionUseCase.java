package com.risk.fraud.application.port.in;

import com.risk.fraud.domain.model.RiskAssessment;

public interface ScoreTransactionUseCase {

    RiskAssessment score(ScoreTransactionCommand command);
}
