package com.buraksenyurt.training.dp.strategy.begin;

import com.buraksenyurt.training.dp.strategy.common.DeliveryType;
import com.buraksenyurt.training.dp.strategy.common.Shipment;

/*
    Sorun: Tüm teslimat tiplerinin fiyatlandırma kuralları tek bir metodun içinde.

    - switch + iç içe if blokları nedeniyle metodun cognitive complexity değeri yüksek
      (SonarQube'un java:S3776 kuralı varsayılan olarak 15 üzerini raporlar).
    - Yeni bir teslimat tipi (ör. DRONE) ya da kampanya kuralı geldiğinde bu metot
      yeniden açılır, yeniden test edilir. Yani OCP ihlali de söz konusu.
    - Bir teslimat tipinin kuralını tek başına test etmek mümkün değil;
      her test tüm switch bloğundan geçmek zorunda.
    - Farklı ekipler (lojistik, kampanya) aynı dosyada değişiklik yapar: merge conflict kaynağı.
 */
public class ShippingCostCalculator {

    public double calculate(Shipment shipment, DeliveryType type) {
        double cost;
        switch (type) {
            case STANDARD:
                if (shipment.orderTotal() >= 750) {
                    cost = 0;
                } else {
                    cost = 39.90;
                    if (shipment.weightKg() > 5) {
                        cost += (shipment.weightKg() - 5) * 4.50;
                    }
                    if (shipment.remoteArea()) {
                        cost += 15;
                    }
                }
                break;
            case EXPRESS:
                cost = 79.90;
                if (shipment.weightKg() > 3) {
                    if (shipment.weightKg() > 10) {
                        cost += 7 * 6.00 + (shipment.weightKg() - 10) * 9.00;
                    } else {
                        cost += (shipment.weightKg() - 3) * 6.00;
                    }
                }
                if (shipment.remoteArea()) {
                    cost *= 1.25;
                }
                break;
            case PICKUP_POINT:
                if (shipment.weightKg() > 10) {
                    throw new IllegalArgumentException("Teslimat noktası 10 kg üzerindeki paketleri kabul etmez");
                }
                if (shipment.orderTotal() >= 300) {
                    cost = 0;
                } else {
                    cost = 19.90;
                }
                break;
            case SAME_DAY:
                if (shipment.distanceKm() > 40) {
                    throw new IllegalArgumentException("Aynı gün teslimat 40 km üzerine yapılamaz");
                }
                cost = 119.90;
                if (shipment.weightKg() > 5) {
                    cost += 25;
                }
                break;                
            default:
                throw new IllegalArgumentException("Bilinmeyen teslimat tipi: " + type);
        }
        return Math.round(cost * 100) / 100.0;
    }
}
