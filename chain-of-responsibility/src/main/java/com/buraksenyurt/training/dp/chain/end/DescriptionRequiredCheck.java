package com.buraksenyurt.training.dp.chain.end;

import java.util.Optional;

import com.buraksenyurt.training.dp.chain.common.TransferRequest;

public class DescriptionRequiredCheck extends TransferCheck {

    private static final double THRESHOLD = 50_000;

    @Override
    protected Optional<String> verify(TransferRequest request) {
        boolean missing = request.description() == null || request.description().isBlank();
        return request.amount() >= THRESHOLD && missing
                ? Optional.of("50.000 TL ve üzeri transferlerde açıklama zorunludur")
                : Optional.empty();
    }
}
