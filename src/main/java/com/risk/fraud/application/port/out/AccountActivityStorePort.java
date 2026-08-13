package com.risk.fraud.application.port.out;

import com.risk.fraud.domain.service.AccountActivity;

public interface AccountActivityStorePort {

    AccountActivity load(String accountId);

    void save(AccountActivity activity);
}
