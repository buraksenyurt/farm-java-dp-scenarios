package com.buraksenyurt.training.dp.decorator.end;

import java.util.function.Consumer;

/*
    Sarmaladığı sağlayıcıya yapılan her çağrıyı ve sonucunu loglar.
    Log hedefi dışarıdan verilir; böylece testte bir listeye, uygulamada SLF4J'ye yazılabilir.
 */
public class LoggingRateProvider implements ExchangeRateProvider {

    private final ExchangeRateProvider delegate;
    private final Consumer<String> log;

    public LoggingRateProvider(ExchangeRateProvider delegate, Consumer<String> log) {
        this.delegate = delegate;
        this.log = log;
    }

    @Override
    public double getRate(String currencyPair) {
        log.accept(currencyPair + " isteniyor");
        try {
            double rate = delegate.getRate(currencyPair);
            log.accept(currencyPair + " = " + rate);
            return rate;
        } catch (RuntimeException e) {
            log.accept(currencyPair + " alınamadı: " + e.getMessage());
            throw e;
        }
    }
}
