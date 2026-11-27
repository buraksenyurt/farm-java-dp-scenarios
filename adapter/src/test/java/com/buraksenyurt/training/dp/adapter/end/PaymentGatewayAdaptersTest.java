package com.buraksenyurt.training.dp.adapter.end;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;

import com.buraksenyurt.training.dp.adapter.common.PaymentResult;
import com.buraksenyurt.training.dp.adapter.common.thirdparty.LegacyBankPos;
import com.buraksenyurt.training.dp.adapter.common.thirdparty.PayFastClient;

class PaymentGatewayAdaptersTest {

    // begin paketindeki (long) (amount * 100) dönüşümü 19.99 için 1998 üretiyordu.
    @Test
    void amountConvertsLiraToKurusWithoutLosingAKurus() {
        assertEquals(1999, Amount.ofLira(19.99).kurus());
        assertEquals(14990, Amount.ofLira(149.90).kurus());
        assertEquals(125050, Amount.ofLira(1250.5).kurus());
    }

    // Geçersiz ve kuruştan küçük hassasiyetli tutarlar yuvarlanmaz, reddedilir.
    @Test
    void amountRejectsInvalidAndSubKurusValues() {
        double[] invalid = {Double.NaN, Double.POSITIVE_INFINITY, 0, -10, 0.001, 1.005};
        for (double value : invalid) {
            assertThrows(IllegalArgumentException.class, () -> Amount.ofLira(value));
        }
    }

    @Test
    void payFastAdapterTranslatesErrorCodes() {
        PaymentGateway gateway = new PayFastAdapter(new PayFastClient());

        PaymentResult result = gateway.charge("ORD-1", Amount.ofLira(60_000));

        assertFalse(result.success());
        assertEquals("Kart limiti yetersiz", result.message());
    }

    @Test
    void bankPosAdapterBuildsRequestInLegacyFormat() {
        String xml = LegacyBankPosAdapter.toRequestXml("ORD-2", Amount.ofLira(1250.5));

        assertEquals("<sale><orderId>ORD-2</orderId><amount>1250,50</amount><currency>949</currency></sale>", xml);
    }

    // Sözleşme testi: iki adapter da aynı tutarı, aynı parasal değerle iletir ve aynı dille cevap verir.
    @Test
    void bothAdaptersSendTheSameMonetaryValue() {
        Amount amount = Amount.ofLira(1005.07);

        PaymentResult payFast = new PayFastAdapter(new PayFastClient()).charge("ORD-3", amount);
        String bankRequest = LegacyBankPosAdapter.toRequestXml("ORD-3", amount);
        PaymentResult bank = new LegacyBankPosAdapter(new LegacyBankPos()).charge("ORD-3", amount);

        assertTrue(payFast.success());
        assertTrue(bank.success());
        assertEquals("PF-ORD-3-100507", payFast.reference());
        assertTrue(bankRequest.contains("<amount>1005,07</amount>"));
    }

    // Sözleşme testi: geçersiz tutar hiçbir sağlayıcıya ulaşmaz.
    @Test
    void invalidAmountsNeverReachAnyGateway() {
        List<String> charged = new ArrayList<>();
        PaymentGateway recording = (orderNo, amount) -> {
            charged.add(orderNo);
            return PaymentResult.ok("FAKE-" + orderNo);
        };
        CheckoutService checkout = new CheckoutService(recording);

        double[] invalid = {Double.NaN, 0, -1, 0.001, 1.005};
        for (double value : invalid) {
            assertFalse(checkout.pay("ORD-X", value).success());
        }
        assertTrue(checkout.pay("ORD-4", 10).success());

        assertEquals(List.of("ORD-4"), charged);
    }

    // Regresyon: banka isteği JVM'in biçimlendirme diline bağlı olmamalı.
    @Test
    void bankRequestDoesNotDependOnDefaultFormatLocale() {
        Locale original = Locale.getDefault(Locale.Category.FORMAT);
        try {
            Locale.setDefault(Locale.Category.FORMAT, Locale.forLanguageTag("ar-EG-u-nu-arab"));

            String xml = LegacyBankPosAdapter.toRequestXml("ORDER", Amount.ofLira(19.99));
            PaymentResult result = new CheckoutService(new LegacyBankPosAdapter(new LegacyBankPos()))
                    .pay("ORDER", 19.99);

            assertTrue(xml.contains("<amount>19,99</amount>"));
            assertTrue(result.success());
        } finally {
            Locale.setDefault(Locale.Category.FORMAT, original);
        }
    }
}
