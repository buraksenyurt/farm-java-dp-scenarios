package com.buraksenyurt.training.dp.decorator.common;

import java.util.Map;

/*
    Merkez bankası / kur sağlayıcı servisini taklit eden istemci.
    Gerçekte bu bir HTTP çağrısıdır: yavaştır, ücretlidir ve zaman zaman hata verir.

    failFirstCalls : İlk kaç çağrının zaman aşımına uğrayacağı (retry senaryosu için).
    Kurlar örnek değerlerdir.
 */
public class RemoteRateClient {

    private static final Map<String, Double> RATES = Map.of(
            "USD/TRY", 42.35,
            "EUR/TRY", 48.90,
            "GBP/TRY", 55.70);

    private int failuresLeft;
    private int callCount;

    public RemoteRateClient() {
        this(0);
    }

    public RemoteRateClient(int failFirstCalls) {
        this.failuresLeft = failFirstCalls;
    }

    public double fetch(String currencyPair) {
        callCount++;
        if (failuresLeft > 0) {
            failuresLeft--;
            throw new IllegalStateException("Kur servisi zaman aşımına uğradı");
        }
        Double rate = RATES.get(currencyPair);
        if (rate == null) {
            throw new IllegalArgumentException("Bilinmeyen kur çifti: " + currencyPair);
        }
        return rate;
    }

    // Uzak servise kaç kez gidildiğini gösterir (cache ve retry etkisini görmek için).
    public int getCallCount() {
        return callCount;
    }
}
