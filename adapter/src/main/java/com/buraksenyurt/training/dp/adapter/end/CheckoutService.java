package com.buraksenyurt.training.dp.adapter.end;

import com.buraksenyurt.training.dp.adapter.common.PaymentResult;

/*
    İş kodu artık yalnızca kendi arayüzünü (PaymentGateway) tanıyor.
    Dışarıdan gelen tutar burada, sistem sınırında bir kez Amount'a çevrilir;
    geçersiz ya da kuruştan küçük hassasiyetli tutar hiçbir sağlayıcıya ulaşmaz.
    Hangi sağlayıcının kullanılacağı dışarıdan verilir (constructor injection);
    yeni sağlayıcı = yeni bir adapter sınıfı, bu sınıfta değişiklik yok.
 */
public class CheckoutService {

    private final PaymentGateway gateway;

    public CheckoutService(PaymentGateway gateway) {
        this.gateway = gateway;
    }

    public PaymentResult pay(String orderNo, double amount) {
        Amount validated;
        try {
            validated = Amount.ofLira(amount);
        } catch (IllegalArgumentException e) {
            return PaymentResult.failed(e.getMessage());
        }
        return gateway.charge(orderNo, validated);
    }
}
