package com.risk.fraud.domain.service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class AccountActivity {

    private final String accountId;
    private final Deque<Instant> recentTransactionTimestamps = new ArrayDeque<>();
    private final Set<String> knownDeviceIds = new HashSet<>();
    private String lastCountryCode;
    private Instant lastTransactionAt;

    private AccountActivity(String accountId) {
        this.accountId = accountId;
    }

    public static AccountActivity empty(String accountId) {
        return new AccountActivity(accountId);
    }

    public static AccountActivity restore(String accountId, List<Instant> recentTimestamps,
                                           Set<String> knownDeviceIds, String lastCountryCode, Instant lastTransactionAt) {
        AccountActivity activity = new AccountActivity(accountId);
        activity.recentTransactionTimestamps.addAll(recentTimestamps);
        activity.knownDeviceIds.addAll(knownDeviceIds);
        activity.lastCountryCode = lastCountryCode;
        activity.lastTransactionAt = lastTransactionAt;
        return activity;
    }

    public synchronized List<Instant> recentTimestampsSnapshot() {
        return new ArrayList<>(recentTransactionTimestamps);
    }

    public synchronized Set<String> knownDeviceIdsSnapshot() {
        return new HashSet<>(knownDeviceIds);
    }

    public String accountId() {
        return accountId;
    }

    public synchronized int countTransactionsSince(Instant windowStart) {
        pruneOlderThan(windowStart);
        return recentTransactionTimestamps.size();
    }

    public synchronized boolean isKnownDevice(String deviceId) {
        return knownDeviceIds.contains(deviceId);
    }

    public synchronized Optional<String> lastCountryCode() {
        return Optional.ofNullable(lastCountryCode);
    }

    public synchronized Optional<Instant> lastTransactionAt() {
        return Optional.ofNullable(lastTransactionAt);
    }

    public synchronized void recordTransaction(Instant occurredAt, String countryCode, String deviceId) {
        recentTransactionTimestamps.addLast(occurredAt);
        pruneOlderThan(occurredAt.minus(Duration.ofHours(24)));
        knownDeviceIds.add(deviceId);
        lastCountryCode = countryCode;
        lastTransactionAt = occurredAt;
    }

    private void pruneOlderThan(Instant cutoff) {
        while (!recentTransactionTimestamps.isEmpty() && recentTransactionTimestamps.peekFirst().isBefore(cutoff)) {
            recentTransactionTimestamps.pollFirst();
        }
    }
}
