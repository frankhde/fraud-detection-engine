package com.risk.fraud.infrastructure.adapter.out.persistence;

import com.risk.fraud.application.port.out.AccountActivityStorePort;
import com.risk.fraud.domain.service.AccountActivity;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class AccountActivityPersistenceAdapter implements AccountActivityStorePort {

    private final AccountActivityJpaRepository repository;

    public AccountActivityPersistenceAdapter(AccountActivityJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public AccountActivity load(String accountId) {
        return repository.findById(accountId)
                .map(this::toDomain)
                .orElseGet(() -> AccountActivity.empty(accountId));
    }

    @Override
    public void save(AccountActivity activity) {
        String timestampsCsv = activity.recentTimestampsSnapshot().stream()
                .map(Instant::toString)
                .collect(Collectors.joining(","));
        String devicesCsv = String.join(",", activity.knownDeviceIdsSnapshot());
        String lastCountry = activity.lastCountryCode().orElse(null);
        Instant lastAt = activity.lastTransactionAt().orElse(null);

        repository.save(new AccountActivityEntity(activity.accountId(), timestampsCsv, devicesCsv, lastCountry, lastAt));
    }

    private AccountActivity toDomain(AccountActivityEntity entity) {
        List<Instant> timestamps = parseCsv(entity.getRecentTimestampsCsv()).stream()
                .map(Instant::parse)
                .toList();
        Set<String> devices = new HashSet<>(parseCsv(entity.getKnownDeviceIdsCsv()));

        return AccountActivity.restore(entity.getAccountId(), timestamps, devices,
                entity.getLastCountryCode(), entity.getLastTransactionAt());
    }

    private List<String> parseCsv(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }
        return Arrays.stream(csv.split(",")).filter(s -> !s.isBlank()).toList();
    }
}
