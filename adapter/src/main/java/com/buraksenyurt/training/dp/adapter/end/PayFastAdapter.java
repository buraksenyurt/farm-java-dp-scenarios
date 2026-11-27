package com.buraksenyurt.training.dp.adapter.end;

import com.buraksenyurt.training.dp.adapter.common.PaymentResult;
import com.buraksenyurt.training.dp.adapter.common.thirdparty.PayFastClient;
import com.buraksenyurt.training.dp.adapter.common.thirdparty.PayFastResponse;

// PayFast SDK'sına dair tüm bilgi (para birimi kodu, hata kodları) yalnızca burada.
public class PayFastAdapter implements PaymentGateway {

    private static final int SUCCESS = 0;
    private static final int LIMIT_EXCEEDED = 12;

    private final PayFastClient client;

    public PayFastAdapter(PayFastClient client) {
        this.client = client;
    }

    @Override
    public PaymentResult charge(String orderNo, Amount amount) {
        PayFastResponse response = client.makePayment(orderNo, amount.kurus(), "TRY");
        return switch (response.code()) {
            case SUCCESS -> PaymentResult.ok(response.transactionRef());
            case LIMIT_EXCEEDED -> PaymentResult.failed("Kart limiti yetersiz");
            default -> PaymentResult.failed("Ödeme alınamadı (PayFast kodu: " + response.code() + ")");
        };
    }
}
