package com.buraksenyurt.training.dp.strategy.common;

/*
    Kargo ücreti hesaplanacak gönderi.

    weightKg   : paket ağırlığı
    distanceKm : depo ile teslimat adresi arasındaki mesafe
    orderTotal : sepet tutarı (ücretsiz kargo eşiği için)
    remoteArea : mobil bölge / uzak ilçe mi?

    Doğrulama record'un compact constructor'ında yapılır. Böylece geçersiz bir gönderi hiç oluşturulamaz
    ve dört stratejinin her biri aynı kontrolü tekrar etmek zorunda kalmaz.
    Bu yapılmasaydı NaN ağırlık Express hesabında 0 TL'ye, negatif ağırlık Standard'da taban ücrete dönüşürdü.

    Sınıf common paketinde olduğu için kural begin ve end sürümlerinin ikisi için de geçerlidir.

    C# karşılığı: record'un primary constructor'ında ya da init accessor'larında doğrulama.
 */
public record Shipment(double weightKg, double distanceKm, double orderTotal, boolean remoteArea) {

    public Shipment {
        // !(x > 0) yazımı NaN'ı da yakalar; "x <= 0" yazılsaydı NaN geçerdi.
        if (!(weightKg > 0) || Double.isInfinite(weightKg)) {
            throw new IllegalArgumentException("Ağırlık sıfırdan büyük, sonlu bir değer olmalı: " + weightKg);
        }
        if (!(distanceKm >= 0) || Double.isInfinite(distanceKm)) {
            throw new IllegalArgumentException("Mesafe negatif olmayan, sonlu bir değer olmalı: " + distanceKm);
        }
        if (!(orderTotal >= 0) || Double.isInfinite(orderTotal)) {
            throw new IllegalArgumentException("Sepet tutarı negatif olmayan, sonlu bir değer olmalı: " + orderTotal);
        }
    }
}
