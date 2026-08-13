package com.risk.fraud.domain.service;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class AccountActivityTest {

    @Test
    void countsOnlyTransactionsWithinWindow() {
        AccountActivity activity = AccountActivity.empty("acc-1");
        Instant now = Instant.now();

        activity.recordTransaction(now.minusSeconds(30), "ES", "device-1");
        activity.recordTransaction(now.minusSeconds(600), "ES", "device-1");
        activity.recordTransaction(now.minusSeconds(3600 * 25), "ES", "device-1");

        int count = activity.countTransactionsSince(now.minusSeconds(120));

        assertThat(count).isEqualTo(1);
    }

    @Test
    void recognisesKnownDevices() {
        AccountActivity activity = AccountActivity.empty("acc-1");
        activity.recordTransaction(Instant.now(), "ES", "device-1");

        assertThat(activity.isKnownDevice("device-1")).isTrue();
        assertThat(activity.isKnownDevice("device-2")).isFalse();
    }

    @Test
    void restoreReproducesEquivalentState() {
        AccountActivity original = AccountActivity.empty("acc-1");
        Instant t1 = Instant.now().minusSeconds(100);
        original.recordTransaction(t1, "ES", "device-1");

        AccountActivity restored = AccountActivity.restore("acc-1", original.recentTimestampsSnapshot(),
                original.knownDeviceIdsSnapshot(), original.lastCountryCode().orElse(null),
                original.lastTransactionAt().orElse(null));

        assertThat(restored.isKnownDevice("device-1")).isTrue();
        assertThat(restored.lastCountryCode()).isEqualTo(original.lastCountryCode());
        assertThat(restored.countTransactionsSince(t1.minusSeconds(1))).isEqualTo(1);
    }
}
