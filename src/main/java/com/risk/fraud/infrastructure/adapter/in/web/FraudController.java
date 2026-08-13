package com.risk.fraud.infrastructure.adapter.in.web;

import com.risk.fraud.application.port.in.GetAssessmentHistoryUseCase;
import com.risk.fraud.application.port.in.ScoreTransactionCommand;
import com.risk.fraud.application.port.in.ScoreTransactionUseCase;
import com.risk.fraud.domain.model.RiskAssessment;
import com.risk.fraud.infrastructure.adapter.in.web.dto.ScoreTransactionRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class FraudController {

    private final ScoreTransactionUseCase scoreTransactionUseCase;
    private final GetAssessmentHistoryUseCase getAssessmentHistoryUseCase;

    public FraudController(ScoreTransactionUseCase scoreTransactionUseCase,
                            GetAssessmentHistoryUseCase getAssessmentHistoryUseCase) {
        this.scoreTransactionUseCase = scoreTransactionUseCase;
        this.getAssessmentHistoryUseCase = getAssessmentHistoryUseCase;
    }

    @PostMapping("/transactions/score")
    public RiskAssessment score(@Valid @RequestBody ScoreTransactionRequest request) {
        Instant occurredAt = request.occurredAt() != null ? request.occurredAt() : Instant.now();
        return scoreTransactionUseCase.score(new ScoreTransactionCommand(request.transactionId(), request.accountId(),
                request.amount(), request.currency(), request.countryCode(), request.deviceId(), occurredAt));
    }

    @GetMapping("/accounts/{accountId}/assessments")
    public List<RiskAssessment> history(@PathVariable String accountId) {
        return getAssessmentHistoryUseCase.historyFor(accountId);
    }
}
