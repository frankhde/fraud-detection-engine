package com.risk.fraud.domain.model;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionInput(String transactionId, String accountId, BigDecimal amount, String currency,
                                String countryCode, String deviceId, Instant occurredAt) {
}
