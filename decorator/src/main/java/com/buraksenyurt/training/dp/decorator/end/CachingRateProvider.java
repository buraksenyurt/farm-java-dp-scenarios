package com.buraksenyurt.training.dp.decorator.end;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Aynı kur çifti için sarmaladığı sağlayıcıya yalnızca bir kez gider.
public class CachingRateProvider implements ExchangeRateProvider {

    private final ExchangeRateProvider delegate;
    private final Map<String, Double> cache = new ConcurrentHashMap<>();

    public CachingRateProvider(ExchangeRateProvider delegate) {
        this.delegate = delegate;
    }

    @Override
    public double getRate(String currencyPair) {
        return cache.computeIfAbsent(currencyPair, delegate::getRate);
    }
}
