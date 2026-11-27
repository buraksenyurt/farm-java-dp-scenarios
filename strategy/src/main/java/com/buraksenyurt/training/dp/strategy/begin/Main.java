package com.buraksenyurt.training.dp.strategy.begin;

import com.buraksenyurt.training.dp.strategy.common.DeliveryType;
import com.buraksenyurt.training.dp.strategy.common.Shipment;

public class Main {

    public static void main(String[] args) {
        System.out.println("Strategy öncesi: tüm kargo kuralları tek bir switch bloğunda.");
        System.out.println("ShippingCostCalculator.calculate metodunu inceleyin...");
        System.out.println();

        ShippingCostCalculator calculator = new ShippingCostCalculator();
        Shipment shipment = new Shipment(7.5, 32, 420.00, false);
        System.out.println("Gönderi: " + shipment);

        for (DeliveryType type : DeliveryType.values()) {
            System.out.printf("  %-13s: %7.2f TL%n", type, calculator.calculate(shipment, type));
        }
    }
}
