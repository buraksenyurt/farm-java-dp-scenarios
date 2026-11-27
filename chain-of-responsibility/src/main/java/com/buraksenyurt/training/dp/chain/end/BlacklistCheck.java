package com.buraksenyurt.training.dp.chain.end;

import java.util.Optional;

import com.buraksenyurt.training.dp.chain.common.AccountDirectory;
import com.buraksenyurt.training.dp.chain.common.TransferRequest;

public class BlacklistCheck extends TransferCheck {

    private final AccountDirectory accounts;

    public BlacklistCheck(AccountDirectory accounts) {
        this.accounts = accounts;
    }

    @Override
    protected Optional<String> verify(TransferRequest request) {
        return accounts.isBlacklisted(request.toIban())
                ? Optional.of("Alıcı hesap kara listede")
                : Optional.empty();
    }
}
