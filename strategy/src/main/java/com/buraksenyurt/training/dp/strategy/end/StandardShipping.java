package com.buraksenyurt.training.dp.strategy.end;

import com.buraksenyurt.training.dp.strategy.common.Shipment;

public class StandardShipping implements ShippingStrategy {

    private static final double FREE_SHIPPING_THRESHOLD = 750;
    private static final double BASE_PRICE = 39.90;
    private static final double INCLUDED_KG = 5;
    private static final double EXTRA_KG_PRICE = 4.50;
    private static final double REMOTE_AREA_FEE = 15;

    @Override
    public double calculate(Shipment shipment) {
        if (shipment.orderTotal() >= FREE_SHIPPING_THRESHOLD) {
            return 0;
        }
        double cost = BASE_PRICE;
        if (shipment.weightKg() > INCLUDED_KG) {
            cost += (shipment.weightKg() - INCLUDED_KG) * EXTRA_KG_PRICE;
        }
        if (shipment.remoteArea()) {
            cost += REMOTE_AREA_FEE;
        }
        return cost;
    }
}