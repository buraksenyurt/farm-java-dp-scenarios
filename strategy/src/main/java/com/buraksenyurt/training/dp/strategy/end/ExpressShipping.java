package com.buraksenyurt.training.dp.strategy.end;

import com.buraksenyurt.training.dp.strategy.common.Shipment;

public class ExpressShipping implements ShippingStrategy {

    private static final double BASE_PRICE = 79.90;
    private static final double INCLUDED_KG = 3;
    private static final double HEAVY_KG = 10;
    private static final double EXTRA_KG_PRICE = 6.00;
    private static final double HEAVY_KG_PRICE = 9.00;
    private static final double REMOTE_AREA_MULTIPLIER = 1.25;

    @Override
    public double calculate(Shipment shipment) {
        double cost = BASE_PRICE + weightSurcharge(shipment.weightKg());
        return shipment.remoteArea() ? cost * REMOTE_AREA_MULTIPLIER : cost;
    }

    private double weightSurcharge(double weightKg) {
        if (weightKg <= INCLUDED_KG) {
            return 0;
        }
        if (weightKg <= HEAVY_KG) {
            return (weightKg - INCLUDED_KG) * EXTRA_KG_PRICE;
        }
        return (HEAVY_KG - INCLUDED_KG) * EXTRA_KG_PRICE + (weightKg - HEAVY_KG) * HEAVY_KG_PRICE;
    }
}
