package com.risk.fraud.infrastructure.adapter.out.persistence;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "account_activity")
public class AccountActivityEntity {

    @Id
    @Column(name = "account_id")
    private String accountId;

    @Column(name = "recent_timestamps", columnDefinition = "TEXT")
    private String recentTimestampsCsv;

    @Column(name = "known_devices", columnDefinition = "TEXT")
    private String knownDeviceIdsCsv;

    @Column(name = "last_country_code")
    private String lastCountryCode;

    @Column(name = "last_transaction_at")
    private Instant lastTransactionAt;

    protected AccountActivityEntity() {
    }

    public AccountActivityEntity(String accountId, String recentTimestampsCsv, String knownDeviceIdsCsv,
                                  String lastCountryCode, Instant lastTransactionAt) {
        this.accountId = accountId;
        this.recentTimestampsCsv = recentTimestampsCsv;
        this.knownDeviceIdsCsv = knownDeviceIdsCsv;
        this.lastCountryCode = lastCountryCode;
        this.lastTransactionAt = lastTransactionAt;
    }

    public String getAccountId() {
        return accountId;
    }

    public String getRecentTimestampsCsv() {
        return recentTimestampsCsv;
    }

    public String getKnownDeviceIdsCsv() {
        return knownDeviceIdsCsv;
    }

    public String getLastCountryCode() {
        return lastCountryCode;
    }

    public Instant getLastTransactionAt() {
        return lastTransactionAt;
    }
}
