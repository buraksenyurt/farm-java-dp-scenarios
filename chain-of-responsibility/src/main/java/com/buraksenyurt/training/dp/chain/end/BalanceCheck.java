package com.buraksenyurt.training.dp.chain.end;

import java.util.Optional;

import com.buraksenyurt.training.dp.chain.common.AccountDirectory;
import com.buraksenyurt.training.dp.chain.common.TransferRequest;

public class BalanceCheck extends TransferCheck {

    private final AccountDirectory accounts;

    public BalanceCheck(AccountDirectory accounts) {
        this.accounts = accounts;
    }

    @Override
    protected Optional<String> verify(TransferRequest request) {
        return accounts.balanceOf(request.fromIban()) < request.amount()
                ? Optional.of("Yetersiz bakiye")
                : Optional.empty();
    }
}
