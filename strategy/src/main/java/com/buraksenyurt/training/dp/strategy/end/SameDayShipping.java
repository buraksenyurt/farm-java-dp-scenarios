package com.buraksenyurt.training.dp.strategy.end;

import com.buraksenyurt.training.dp.strategy.common.Shipment;

public class SameDayShipping implements ShippingStrategy {

    private static final double MAX_DISTANCE_KM = 40;
    private static final double BASE_PRICE = 119.90;
    private static final double HEAVY_KG = 5;
    private static final double HEAVY_PACKAGE_FEE = 25;

    @Override
    public double calculate(Shipment shipment) {
        if (shipment.distanceKm() > MAX_DISTANCE_KM) {
            throw new IllegalArgumentException("Aynı gün teslimat 40 km üzerine yapılamaz");
        }
        return shipment.weightKg() > HEAVY_KG ? BASE_PRICE + HEAVY_PACKAGE_FEE : BASE_PRICE;
    }
}
