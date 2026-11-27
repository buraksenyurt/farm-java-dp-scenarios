package com.buraksenyurt.training.dp.adapter.common.thirdparty;

/*
    Hayali bir sanal POS sağlayıcısının SDK sınıfı. Bu paketteki kodlar "bize ait değil":
    bir jar dosyasıyla geliyormuş gibi düşünün, değiştiremeyiz.

    Bu SDK'nın kendine has kuralları:
      - Tutar kuruş cinsinden long olarak beklenir (149.90 TL -> 14990).
      - Para birimi ISO harf koduyla verilir ("TRY").
      - Sonuç sayısal bir kod ile döner: 0 başarılı, diğerleri hata.
 */
public class PayFastClient {

    private static final long LIMIT_IN_KURUS = 5_000_000;

    public PayFastResponse makePayment(String merchantOrderRef, long amountInKurus, String currencyCode) {
        if (amountInKurus > LIMIT_IN_KURUS) {
            return new PayFastResponse(12, null);
        }
        return new PayFastResponse(0, "PF-" + merchantOrderRef + "-" + amountInKurus);
    }
}
