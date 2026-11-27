package com.buraksenyurt.training.dp.chain.common;

// Havale / EFT talebi.
public record TransferRequest(String fromIban, String toIban, double amount, String description) {
}
