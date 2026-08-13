package com.risk.fraud.infrastructure.adapter.out.persistence;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "rule_config")
public class RuleConfigEntity {

    @Id
    private Long id;

    @Column(name = "velocity_window_minutes", nullable = false)
    private int velocityWindowMinutes;
    @Column(name = "velocity_max_transactions", nullable = false)
    private int velocityMaxTransactions;
    @Column(name = "velocity_score", nullable = false)
    private int velocityScore;
    @Column(name = "amount_threshold", nullable = false, precision = 19, scale = 2)
    private BigDecimal amountThreshold;
    @Column(name = "amount_score", nullable = false)
    private int amountScore;
    @Column(name = "impossible_travel_min_minutes", nullable = false)
    private int impossibleTravelMinMinutes;
    @Column(name = "impossible_travel_score", nullable = false)
    private int impossibleTravelScore;
    @Column(name = "new_device_score", nullable = false)
    private int newDeviceScore;
    @Column(name = "review_threshold", nullable = false)
    private int reviewThreshold;
    @Column(name = "decline_threshold", nullable = false)
    private int declineThreshold;

    protected RuleConfigEntity() {
    }

    public int getVelocityWindowMinutes() {
        return velocityWindowMinutes;
    }

    public int getVelocityMaxTransactions() {
        return velocityMaxTransactions;
    }

    public int getVelocityScore() {
        return velocityScore;
    }

    public BigDecimal getAmountThreshold() {
        return amountThreshold;
    }

    public int getAmountScore() {
        return amountScore;
    }

    public int getImpossibleTravelMinMinutes() {
        return impossibleTravelMinMinutes;
    }

    public int getImpossibleTravelScore() {
        return impossibleTravelScore;
    }

    public int getNewDeviceScore() {
        return newDeviceScore;
    }

    public int getReviewThreshold() {
        return reviewThreshold;
    }

    public int getDeclineThreshold() {
        return declineThreshold;
    }
}
