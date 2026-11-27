package com.buraksenyurt.training.dp.adapter.end;

import com.buraksenyurt.training.dp.adapter.common.thirdparty.LegacyBankPos;
import com.buraksenyurt.training.dp.adapter.common.thirdparty.PayFastClient;

/*
    Adapter sonrası: her sağlayıcının API detayı kendi adapter sınıfında.

    Fark nedir? begin paketinde CheckoutService kuruş dönüşümünü, XML formatını ve
    hata kodlarını biliyordu. Burada yalnızca PaymentGateway arayüzünü biliyor.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("Adapter sonrası: iş kodu yalnızca PaymentGateway arayüzünü tanıyor.");
        System.out.println();

        CheckoutService withPayFast = new CheckoutService(new PayFastAdapter(new PayFastClient()));
        CheckoutService withBankPos = new CheckoutService(new LegacyBankPosAdapter(new LegacyBankPos()));

        System.out.println("PAYFAST  149.90 TL -> " + withPayFast.pay("ORD-1", 149.90));
        System.out.println("BANKPOS 1250.50 TL -> " + withBankPos.pay("ORD-2", 1250.50));
        System.out.println("BANKPOS   25000 TL -> " + withBankPos.pay("ORD-3", 25_000));

        // Tutar sınırda bir kez kuruşa çevriliyor: referans 1999 ile bitiyor.
        System.out.println("PAYFAST   19.99 TL -> " + withPayFast.pay("ORD-4", 19.99));

        // Kuruştan küçük hassasiyet yuvarlanmıyor, reddediliyor (begin'de PayFast 100 kuruş, banka 1,01 TL çekerdi).
        System.out.println("PAYFAST   1.005 TL -> " + withPayFast.pay("ORD-5", 1.005));
    }
}
