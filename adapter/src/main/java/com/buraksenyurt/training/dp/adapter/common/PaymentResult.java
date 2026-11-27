package com.buraksenyurt.training.dp.adapter.common;

// Uygulamamızın kendi dilinde ödeme sonucu.
public record PaymentResult(boolean success, String reference, String message) {

    public static PaymentResult ok(String reference) {
        return new PaymentResult(true, reference, "Ödeme alındı");
    }

    public static PaymentResult failed(String message) {
        return new PaymentResult(false, null, message);
    }
}
