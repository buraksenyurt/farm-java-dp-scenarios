package com.buraksenyurt.training.dp.strategy.end;

import java.util.EnumMap;
import java.util.Map;

import com.buraksenyurt.training.dp.strategy.common.DeliveryType;
import com.buraksenyurt.training.dp.strategy.common.Shipment;

/*
    Context: Hangi stratejinin çalışacağını seçer, hesaplamayı ona devreder.

    begin paketindeki switch bloğu buradaki Map araması ile yer değiştirdi.
    Bu sınıf artık hiçbir fiyatlandırma kuralı bilmiyor; sadece yuvarlama gibi
    tüm tipler için ortak olan işi yapıyor.

    Alternatifler:
      - Stratejiyi enum sabitlerinin içine gömmek (DeliveryType.STANDARD.calculate(...)).
        Az sayıda ve nadiren değişen kural için yeterlidir ama kurallar enum dosyasında toplanır.
      - Spring / CDI kullanılan projelerde Map<String, ShippingStrategy> doğrudan inject edilebilir;
        bu durumda register metoduna da gerek kalmaz.
      - C# tarafında IServiceProvider.GetRequiredKeyedService<IShippingStrategy>(type) aynı işi görür.
 */
public class ShippingCostCalculator {

    private final Map<DeliveryType, ShippingStrategy> strategies = new EnumMap<>(DeliveryType.class);

    public ShippingCostCalculator() {
        strategies.put(DeliveryType.STANDARD, new StandardShipping());
        strategies.put(DeliveryType.EXPRESS, new ExpressShipping());
        strategies.put(DeliveryType.PICKUP_POINT, new PickupPointShipping());
        strategies.put(DeliveryType.SAME_DAY, new SameDayShipping());
    }

    // Çalışma zamanında strateji değiştirmek (ör. kampanya dönemi) için.
    public void register(DeliveryType type, ShippingStrategy strategy) {
        strategies.put(type, strategy);
    }

    public double calculate(Shipment shipment, DeliveryType type) {
        ShippingStrategy strategy = strategies.get(type);
        if (strategy == null) {
            throw new IllegalArgumentException("Bilinmeyen teslimat tipi: " + type);
        }
        return Math.round(strategy.calculate(shipment) * 100) / 100.0;
    }
}
