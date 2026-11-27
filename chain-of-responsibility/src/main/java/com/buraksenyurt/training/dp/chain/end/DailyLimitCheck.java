package com.buraksenyurt.training.dp.chain.end;

import java.util.Optional;

import com.buraksenyurt.training.dp.chain.common.AccountDirectory;
import com.buraksenyurt.training.dp.chain.common.TransferRequest;

public class DailyLimitCheck extends TransferCheck {

    private final AccountDirectory accounts;
    private final double dailyLimit;

    public DailyLimitCheck(AccountDirectory accounts, double dailyLimit) {
        this.accounts = accounts;
        this.dailyLimit = dailyLimit;
    }

    @Override
    protected Optional<String> verify(TransferRequest request) {
        return accounts.dailyTotalOf(request.fromIban()) + request.amount() > dailyLimit
                ? Optional.of("Günlük transfer limiti aşılıyor")
                : Optional.empty();
    }
}
