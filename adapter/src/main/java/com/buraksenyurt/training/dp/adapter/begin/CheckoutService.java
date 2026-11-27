package com.buraksenyurt.training.dp.adapter.begin;

import java.util.Locale;

import com.buraksenyurt.training.dp.adapter.common.PaymentResult;
import com.buraksenyurt.training.dp.adapter.common.thirdparty.LegacyBankPos;
import com.buraksenyurt.training.dp.adapter.common.thirdparty.PayFastClient;
import com.buraksenyurt.training.dp.adapter.common.thirdparty.PayFastResponse;

/*
    Sorun: İş kodu (sipariş ödemesi almak), her ödeme sağlayıcısının kendine has
    API detaylarını (kuruş dönüşümü, XML formatı, hata kodları) doğrudan biliyor.

    - Yeni bir sağlayıcı = yeni bir "else if" dalı + bu sınıfa yeni bir bağımlılık.
    - Dönüşüm kuralları iş kodunun içine dağılmış durumda ve hataya açık.
      Aşağıdaki (long) (amount * 100) satırında gizli bir hata var: 19.99 TL için
      19.99 * 100 = 1998.9999999999998 olduğundan müşteriden 1 kuruş eksik çekilir.
      Aynı dönüşüm iade, taksit gibi başka servislere de kopyalandıysa hata her yerde tekrarlanır.
    - Sağlayıcı SDK'sı sürüm değiştirdiğinde iş kodu değişmek zorunda kalır.
    - CheckoutService gerçek SDK'lar olmadan test edilemez.
 */
public class CheckoutService {

    private final PayFastClient payFastClient = new PayFastClient();
    private final LegacyBankPos legacyBankPos = new LegacyBankPos();

    public PaymentResult pay(String provider, String orderNo, double amount) {
        if ("PAYFAST".equals(provider)) {
            long amountInKurus = (long) (amount * 100);
            PayFastResponse response = payFastClient.makePayment(orderNo, amountInKurus, "TRY");
            if (response.code() == 0) {
                return PaymentResult.ok(response.transactionRef());
            } else if (response.code() == 12) {
                return PaymentResult.failed("Kart limiti yetersiz");
            } else {
                return PaymentResult.failed("Ödeme alınamadı (PayFast kodu: " + response.code() + ")");
            }
        } else if ("BANKPOS".equals(provider)) {
            String xml = "<sale><orderId>" + orderNo + "</orderId><amount>"
                    + String.format(Locale.ROOT, "%.2f", amount).replace('.', ',')
                    + "</amount><currency>949</currency></sale>";
            String response = legacyBankPos.process(xml);
            String code = response.substring(response.indexOf("<code>") + 6, response.indexOf("</code>"));
            if ("00".equals(code)) {
                String auth = response.substring(response.indexOf("<auth>") + 6, response.indexOf("</auth>"));
                return PaymentResult.ok(auth);
            } else if ("51".equals(code)) {
                return PaymentResult.failed("Kart limiti yetersiz");
            } else {
                return PaymentResult.failed("Ödeme alınamadı (banka kodu: " + code + ")");
            }
        } else {
            throw new IllegalArgumentException("Bilinmeyen ödeme sağlayıcısı: " + provider);
        }
    }
}
