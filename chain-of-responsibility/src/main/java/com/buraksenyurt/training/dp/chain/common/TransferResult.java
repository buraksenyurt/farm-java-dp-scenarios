package com.buraksenyurt.training.dp.chain.common;

public record TransferResult(boolean approved, String reason) {

    public static TransferResult approve() {
        return new TransferResult(true, "Onaylandı");
    }

    public static TransferResult reject(String reason) {
        return new TransferResult(false, reason);
    }
}
