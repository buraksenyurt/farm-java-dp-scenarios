package com.buraksenyurt.training.dp.strategy.end;

import com.buraksenyurt.training.dp.strategy.common.Shipment;

/*
    Strategy: Birbirinin yerine geçebilen algoritmaları ortak bir sözleşme arkasına alır.

    Her teslimat tipinin fiyatlandırma kuralı bu arayüzü uygulayan ayrı bir sınıftır.
    Tek metotlu bir arayüz olduğu için lambda ile de yazılabilir (bkz. testler).

    C# karşılığı: IShippingStrategy arayüzü ya da doğrudan Func<Shipment, decimal>.
 */
@FunctionalInterface
public interface ShippingStrategy {

    double calculate(Shipment shipment);
}
