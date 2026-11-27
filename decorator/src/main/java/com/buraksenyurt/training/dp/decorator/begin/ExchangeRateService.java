package com.buraksenyurt.training.dp.decorator.begin;

import java.util.HashMap;
import java.util.Map;

import com.buraksenyurt.training.dp.decorator.common.RemoteRateClient;

/*
    Sorun: Asıl iş (kuru getirmek) tek satır; geri kalan her şey araya giren
    yan sorumluluklar (cache, log, retry) ve bunları açıp kapatan bayraklar.

    - Her yeni yetenek (ör. süre ölçümü, circuit breaker) = yeni bir boolean parametre
      + bu metodun içine yeni if blokları. Kombinasyon sayısı katlanarak artar.
    - Yetenekler birbirine dolanmış durumda: retry döngüsünün içinde log, onun dışında cache...
      "Önce cache mi, önce log mu?" sorusunun cevabı kodun içine gömülü, değiştirilemiyor.
    - Aynı cache / retry mantığı başka bir servis için gerektiğinde kopyalanmak zorunda.
    - Alternatif olarak kalıtım denenirse sınıf patlaması yaşanır:
      CachedService, LoggedService, CachedLoggedService, CachedLoggedRetryingService...
 */
public class ExchangeRateService {

    private final RemoteRateClient client;
    private final boolean cacheEnabled;
    private final boolean loggingEnabled;
    private final int maxAttempts;
    private final Map<String, Double> cache = new HashMap<>();

    public ExchangeRateService(RemoteRateClient client, boolean cacheEnabled,
             boolean loggingEnabled, int maxAttempts) {
        this.client = client;
        this.cacheEnabled = cacheEnabled;
        this.loggingEnabled = loggingEnabled;
        this.maxAttempts = maxAttempts;
    }

    public double getRate(String currencyPair) {
        if (cacheEnabled) {
            if (cache.containsKey(currencyPair)) {
                if (loggingEnabled) {
                    System.out.println("  [LOG] " + currencyPair + " cache'ten okundu");
                }
                return cache.get(currencyPair);
            }
        }

        int attempt = 0;
        while (true) {
            attempt++;
            try {
                if (loggingEnabled) {
                    System.out.println("  [LOG] " + currencyPair + " için servise gidiliyor (deneme " + attempt + ")");
                }
                double rate = client.fetch(currencyPair);
                if (cacheEnabled) {
                    cache.put(currencyPair, rate);
                }
                if (loggingEnabled) {
                    System.out.println("  [LOG] " + currencyPair + " = " + rate);
                }
                return rate;
            } catch (IllegalStateException e) {
                if (attempt >= maxAttempts) {
                    if (loggingEnabled) {
                        System.out.println("  [LOG] " + currencyPair + " alınamadı: " + e.getMessage());
                    }
                    throw e;
                }
            }
        }
    }
}
