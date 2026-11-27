package com.buraksenyurt.training.dp.decorator.end;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/*
    Süreli cache: bir kur, belirtilen süre (time-to-live) dolana kadar cache'ten döner,
    süre dolunca sarmalanan sağlayıcıdan yeniden alınır.

    CachingRateProvider ilk kuru nesnenin ömrü boyunca saklar. Gün içinde değişen döviz kurları için
    bu kabul edilemez; bu sınıf aynı arayüzü uygulayan ikinci bir dekoratör olarak o ihtiyacı karşılar.
    Hangisinin kullanılacağına, nesneler oluşturulurken karar verilir; istemci kodu değişmez.

    Saat dışarıdan verilir (java.time.Clock). Böylece testte zamanı ileri sarmak için beklemek gerekmez.
    C# karşılığı: TimeProvider (.NET 8) ve IMemoryCache'in AbsoluteExpirationRelativeToNow ayarı.
 */
public class ExpiringCachingRateProvider implements ExchangeRateProvider {

    private record Entry(double rate, Instant fetchedAt) {
    }

    private final ExchangeRateProvider delegate;
    private final Duration timeToLive;
    private final Clock clock;
    private final Map<String, Entry> cache = new ConcurrentHashMap<>();

    public ExpiringCachingRateProvider(ExchangeRateProvider delegate, Duration timeToLive) {
        this(delegate, timeToLive, Clock.systemUTC());
    }

    public ExpiringCachingRateProvider(ExchangeRateProvider delegate, Duration timeToLive, Clock clock) {
        if (timeToLive.isNegative() || timeToLive.isZero()) {
            throw new IllegalArgumentException("Cache süresi sıfırdan büyük olmalı");
        }
        this.delegate = delegate;
        this.timeToLive = timeToLive;
        this.clock = clock;
    }

    @Override
    public double getRate(String currencyPair) {
        return cache.compute(currencyPair, (pair, cached) ->
                cached != null && isFresh(cached)
                        ? cached
                        : new Entry(delegate.getRate(pair), clock.instant()))
                .rate();
    }

    private boolean isFresh(Entry entry) {
        return clock.instant().isBefore(entry.fetchedAt().plus(timeToLive));
    }
}
