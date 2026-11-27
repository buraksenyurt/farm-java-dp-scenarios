package com.buraksenyurt.training.dp.decorator.end;

// Geçici hatalarda (zaman aşımı) sarmaladığı sağlayıcıyı tekrar dener.
public class RetryingRateProvider implements ExchangeRateProvider {

    private final ExchangeRateProvider delegate;
    private final int maxAttempts;

    public RetryingRateProvider(ExchangeRateProvider delegate, int maxAttempts) {
        if (maxAttempts < 1) {
            throw new IllegalArgumentException("maxAttempts en az 1 olmalı");
        }
        this.delegate = delegate;
        this.maxAttempts = maxAttempts;
    }

    @Override
    public double getRate(String currencyPair) {
        IllegalStateException lastError = null;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                return delegate.getRate(currencyPair);
            } catch (IllegalStateException e) {
                lastError = e;
            }
        }
        throw lastError;
    }
}
