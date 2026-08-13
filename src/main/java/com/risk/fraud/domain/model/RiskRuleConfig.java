package com.risk.fraud.domain.model;

import java.math.BigDecimal;

public record RiskRuleConfig(int velocityWindowMinutes, int velocityMaxTransactions, int velocityScore,
                              BigDecimal amountThreshold, int amountScore,
                              int impossibleTravelMinMinutes, int impossibleTravelScore,
                              int newDeviceScore, int reviewThreshold, int declineThreshold) {

    public static RiskRuleConfig defaults() {
        return new RiskRuleConfig(10, 3, 30, new BigDecimal("2000.00"), 25, 60, 40, 15, 40, 80);
    }
}
