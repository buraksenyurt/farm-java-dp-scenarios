package com.buraksenyurt.training.dp.adapter.end;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/*
    Ödeme tutarı (value object). Tutar sistem sınırında bir kez doğrulanır ve kuruş cinsinden
    long olarak saklanır. Adapter'lar bu değeri yalnızca kendi formatlarına çevirir;
    hiçbiri yuvarlama ya da geçerlilik kararı vermez.

    Neden gerekli? Aynı double değeri iki farklı yoldan çevirmek farklı sonuç verebilir:
      Math.round(1.005 * 100)                         -> 100   (1.005 double olarak 1.00499... tutulur)
      String.format(Locale.ROOT, "%.2f", 1.005)       -> "1.01"
    Bu sınıftan önce PayFast 100 kuruş, banka 1,01 TL çekiyordu.

    Kurallar:
      - NaN ve sonsuz değerler reddedilir.
      - Tutar sıfırdan büyük olmalıdır.
      - Kuruştan küçük hassasiyet (0.001, 1.005) yuvarlanmaz, reddedilir.

    C# karşılığı: decimal tipi bu sorunların çoğunu baştan çözer; Java'da karşılığı BigDecimal'dır.
 */
public record Amount(long kurus) {

    public Amount {
        if (kurus <= 0) {
            throw new IllegalArgumentException("Tutar sıfırdan büyük olmalı");
        }
    }

    public static Amount ofLira(double lira) {
        if (!Double.isFinite(lira)) {
            throw new IllegalArgumentException("Geçersiz tutar");
        }
        if (!(lira > 0)) {
            throw new IllegalArgumentException("Tutar sıfırdan büyük olmalı");
        }
        // BigDecimal.valueOf, double'ın kısa ondalık gösterimini kullanır: 19.99 -> "19.99"
        BigDecimal value = BigDecimal.valueOf(lira);
        try {
            return new Amount(value.setScale(2, RoundingMode.UNNECESSARY).movePointRight(2).longValueExact());
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Tutar en fazla iki ondalık basamak içerebilir: " + value.toPlainString());
        }
    }

    // Banka formatı için: 125050 -> "1250,50"
    // Locale.ROOT şart: başka bir sisteme giden metin JVM'in dil ayarına bağlı olmamalı.
    // Varsayılan dil ör. ar-EG-u-nu-arab olsaydı %d rakamları Arap-Hint rakamlarıyla (١٩) yazılırdı
    // ve banka bu tutarı okuyamazdı.
    public String toLiraText(char decimalSeparator) {
        return String.format(Locale.ROOT, "%d%c%02d", kurus / 100, decimalSeparator, kurus % 100);
    }
}
