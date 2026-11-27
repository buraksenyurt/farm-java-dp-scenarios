package com.buraksenyurt.training.dp.strategy.end;

import com.buraksenyurt.training.dp.strategy.common.DeliveryType;
import com.buraksenyurt.training.dp.strategy.common.Shipment;

/*
    Strategy sonrası: her teslimat tipinin kuralı kendi sınıfında.

    Fark nedir? begin paketinde calculate metodu tüm kuralları biliyordu.
    Burada ShippingCostCalculator yalnızca doğru stratejiyi seçiyor.
    Sonuçlar begin ile birebir aynı (bkz. ShippingCostCalculatorTest.sameResultsAsBeginVersion).
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("Strategy sonrası: her teslimat tipinin kuralı ayrı bir sınıfta.");
        System.out.println();

        ShippingCostCalculator calculator = new ShippingCostCalculator();
        Shipment shipment = new Shipment(7.5, 32, 420.00, false);
        System.out.println("Gönderi: " + shipment);
        printAll(calculator, shipment);

        // Kampanya: Kasım ayı boyunca Express kargo sabit 49.90 TL.
        // Mevcut hiçbir sınıfa dokunmadan, çalışma zamanında strateji değiştiriyoruz.
        System.out.println();
        System.out.println("Kasım kampanyası devrede (Express sabit 49.90 TL):");
        calculator.register(DeliveryType.EXPRESS, s -> 49.90);
        printAll(calculator, shipment);
    }

    private static void printAll(ShippingCostCalculator calculator, Shipment shipment) {
        for (DeliveryType deliveryType : DeliveryType.values()) {
            System.out.printf("  %-13s: %7.2f TL%n", deliveryType, calculator.calculate(shipment, deliveryType));
        }
    }
}
