package com.risk.fraud.application.port.in;

import java.math.BigDecimal;
import java.time.Instant;

public record ScoreTransactionCommand(String transactionId, String accountId, BigDecimal amount, String currency,
                                       String countryCode, String deviceId, Instant occurredAt) {
}
