package com.buraksenyurt.training.dp.decorator.end;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.buraksenyurt.training.dp.decorator.common.RemoteRateClient;

class ExchangeRateProviderDecoratorsTest {

    @Test
    void cachingCallsRemoteServiceOnlyOncePerCurrencyPair() {
        RemoteRateClient client = new RemoteRateClient();
        ExchangeRateProvider provider = new CachingRateProvider(new RemoteExchangeRateProvider(client));

        provider.getRate("USD/TRY");
        provider.getRate("USD/TRY");
        provider.getRate("EUR/TRY");

        assertEquals(2, client.getCallCount());
    }

    @Test
    void retryingRecoversFromTemporaryFailures() {
        RemoteRateClient flaky = new RemoteRateClient(2);
        ExchangeRateProvider provider = new RetryingRateProvider(new RemoteExchangeRateProvider(flaky), 3);

        assertEquals(42.35, provider.getRate("USD/TRY"), 1e-9);
        assertEquals(3, flaky.getCallCount());
    }

    @Test
    void retryingGivesUpAfterMaxAttempts() {
        RemoteRateClient down = new RemoteRateClient(5);
        ExchangeRateProvider provider = new RetryingRateProvider(new RemoteExchangeRateProvider(down), 3);

        assertThrows(IllegalStateException.class, () -> provider.getRate("USD/TRY"));
        assertEquals(3, down.getCallCount());
    }

    // Dekoratörler sahte (lambda) bir sağlayıcıyla, gerçek servis olmadan test edilebilir.
    @Test
    void loggingRecordsRequestAndResult() {
        List<String> logs = new ArrayList<>();
        ExchangeRateProvider provider = new LoggingRateProvider(pair -> 10.0, logs::add);

        provider.getRate("XAU/TRY");

        assertEquals(List.of("XAU/TRY isteniyor", "XAU/TRY = 10.0"), logs);
    }

    // Sarmalama sırası davranışı belirler.
    @Test
    void decorationOrderDecidesWhetherCachedCallsAreLogged() {
        List<String> innerLogs = new ArrayList<>();
        ExchangeRateProvider cacheOutside =
                new CachingRateProvider(new LoggingRateProvider(pair -> 10.0, innerLogs::add));
        cacheOutside.getRate("USD/TRY");
        cacheOutside.getRate("USD/TRY");

        List<String> outerLogs = new ArrayList<>();
        ExchangeRateProvider logOutside =
                new LoggingRateProvider(new CachingRateProvider(pair -> 10.0), outerLogs::add);
        logOutside.getRate("USD/TRY");
        logOutside.getRate("USD/TRY");

        assertEquals(2, innerLogs.size()); // ikinci çağrı cache'ten döndü, loglanmadı
        assertEquals(4, outerLogs.size()); // iki çağrı da loglandı
    }

    // Süreli cache: süre dolana kadar aynı kur, süre dolunca güncel kur döner.
    @Test
    void expiringCacheRefreshesRateAfterTimeToLive() {
        MutableClock clock = new MutableClock(Instant.parse("2026-11-27T09:00:00Z"));
        double[] marketRate = {42.35};
        int[] calls = {0};
        ExchangeRateProvider market = pair -> {
            calls[0]++;
            return marketRate[0];
        };
        ExchangeRateProvider provider = new ExpiringCachingRateProvider(market, Duration.ofMinutes(5), clock);

        assertEquals(42.35, provider.getRate("USD/TRY"), 1e-9);
        marketRate[0] = 42.80;

        clock.advance(Duration.ofMinutes(4));
        assertEquals(42.35, provider.getRate("USD/TRY"), 1e-9); // hâlâ taze, servise gidilmedi
        assertEquals(1, calls[0]);

        clock.advance(Duration.ofMinutes(1));
        assertEquals(42.80, provider.getRate("USD/TRY"), 1e-9); // süre doldu, güncel kur alındı
        assertEquals(2, calls[0]);
    }

    // Kalıcı cache ile süreli cache aynı arayüzü uygular; fark yalnızca kurulumdadır.
    @Test
    void permanentCacheKeepsFirstRateForever() {
        double[] marketRate = {42.35};
        ExchangeRateProvider provider = new CachingRateProvider(pair -> marketRate[0]);

        provider.getRate("USD/TRY");
        marketRate[0] = 42.80;

        assertEquals(42.35, provider.getRate("USD/TRY"), 1e-9);
    }

    @Test
    void expiringCacheRejectsNonPositiveTimeToLive() {
        assertThrows(IllegalArgumentException.class,
                () -> new ExpiringCachingRateProvider(pair -> 1.0, Duration.ZERO));
    }

    // Testte zamanı beklemeden ileri sarmak için basit bir saat.
    private static final class MutableClock extends Clock {
        private Instant now;

        MutableClock(Instant start) {
            this.now = start;
        }

        void advance(Duration duration) {
            now = now.plus(duration);
        }

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }
}
