package com.buraksenyurt.training.dp.strategy.end;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.buraksenyurt.training.dp.strategy.common.DeliveryType;
import com.buraksenyurt.training.dp.strategy.common.Shipment;

class ShippingCostCalculatorTest {

    private final ShippingCostCalculator calculator = new ShippingCostCalculator();

    // Refactoring davranışı değiştirmemeli: begin ve end aynı girdiye aynı cevabı vermeli.
    @Test
    void sameResultsAsBeginVersion() {
        var legacy = new com.buraksenyurt.training.dp.strategy.begin.ShippingCostCalculator();
        List<Shipment> shipments = List.of(
                new Shipment(1, 10, 100, false),
                new Shipment(4, 35, 299.99, true),
                new Shipment(7.5, 32, 420, false),
                new Shipment(10, 40, 750, true),
                new Shipment(3, 600, 300, false));

        for (Shipment shipment : shipments) {
            for (DeliveryType type : DeliveryType.values()) {
                if (type == DeliveryType.SAME_DAY && shipment.distanceKm() > 40) {
                    continue; // her iki sürümde de hata fırlatır, aşağıda ayrıca test ediliyor
                }
                assertEquals(legacy.calculate(shipment, type), calculator.calculate(shipment, type), 1e-9,
                        () -> type + " için fark var: " + shipment);
            }
        }
    }

    // Bir kural artık tek başına, diğerlerinden bağımsız test edilebilir.
    @Test
    void expressAppliesTieredWeightSurcharge() {
        ShippingStrategy express = new ExpressShipping();

        assertEquals(79.90, express.calculate(new Shipment(3, 10, 100, false)), 1e-9);
        assertEquals(79.90 + 2 * 6.00, express.calculate(new Shipment(5, 10, 100, false)), 1e-9);
        assertEquals(79.90 + 7 * 6.00 + 2 * 9.00, express.calculate(new Shipment(12, 10, 100, false)), 1e-9);
    }

    @Test
    void sameDayRejectsLongDistance() {
        Shipment farAway = new Shipment(1, 41, 100, false);

        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(farAway, DeliveryType.SAME_DAY));
    }

    // Geçersiz değerler gönderi oluşturulurken reddedilir; hiçbir strateji bunlarla karşılaşmaz.
    @Test
    void invalidShipmentCannotBeCreated() {
        assertThrows(IllegalArgumentException.class, () -> new Shipment(Double.NaN, 10, 100, false));
        assertThrows(IllegalArgumentException.class, () -> new Shipment(0, 10, 100, false));
        assertThrows(IllegalArgumentException.class, () -> new Shipment(-50, 10, 100, false));
        assertThrows(IllegalArgumentException.class, () -> new Shipment(Double.POSITIVE_INFINITY, 10, 100, false));
        assertThrows(IllegalArgumentException.class, () -> new Shipment(1, -1, 100, false));
        assertThrows(IllegalArgumentException.class, () -> new Shipment(1, Double.NaN, 100, false));
        assertThrows(IllegalArgumentException.class, () -> new Shipment(1, 10, -0.01, false));
        assertThrows(IllegalArgumentException.class, () -> new Shipment(1, 10, Double.NaN, false));

        // Sınır değerler geçerlidir: depoya sıfır mesafe, boş sepet.
        assertEquals(39.90, calculator.calculate(new Shipment(1, 0, 0, false), DeliveryType.STANDARD), 1e-9);
    }

    // Kampanya gibi geçici kurallar mevcut sınıflara dokunmadan devreye alınabilir.
    @Test
    void strategyCanBeReplacedAtRuntime() {
        calculator.register(DeliveryType.EXPRESS, shipment -> 49.90);

        assertEquals(49.90, calculator.calculate(new Shipment(20, 10, 100, true), DeliveryType.EXPRESS), 1e-9);
    }
}
