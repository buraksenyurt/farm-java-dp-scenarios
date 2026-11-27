package com.buraksenyurt.training.dp.strategy.end;

import com.buraksenyurt.training.dp.strategy.common.Shipment;

public class PickupPointShipping implements ShippingStrategy {

    private static final double MAX_KG = 10;
    private static final double FREE_SHIPPING_THRESHOLD = 300;
    private static final double BASE_PRICE = 19.90;

    @Override
    public double calculate(Shipment shipment) {
        if (shipment.weightKg() > MAX_KG) {
            throw new IllegalArgumentException("Teslimat noktası 10 kg üzerindeki paketleri kabul etmez");
        }
        return shipment.orderTotal() >= FREE_SHIPPING_THRESHOLD ? 0 : BASE_PRICE;
    }
}
