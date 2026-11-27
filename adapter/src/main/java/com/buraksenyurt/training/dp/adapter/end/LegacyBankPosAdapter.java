package com.buraksenyurt.training.dp.adapter.end;

import com.buraksenyurt.training.dp.adapter.common.PaymentResult;
import com.buraksenyurt.training.dp.adapter.common.thirdparty.LegacyBankPos;

// Banka POS kütüphanesine dair tüm bilgi (XML formatı, virgüllü tutar, cevap kodları) yalnızca burada.
public class LegacyBankPosAdapter implements PaymentGateway {

    private static final String TRY_NUMERIC_CODE = "949";

    private final LegacyBankPos pos;

    public LegacyBankPosAdapter(LegacyBankPos pos) {
        this.pos = pos;
    }

    @Override
    public PaymentResult charge(String orderNo, Amount amount) {
        String response = pos.process(toRequestXml(orderNo, amount));
        String code = valueOf(response, "code");
        return switch (code) {
            case "00" -> PaymentResult.ok(valueOf(response, "auth"));
            case "51" -> PaymentResult.failed("Kart limiti yetersiz");
            default -> PaymentResult.failed("Ödeme alınamadı (banka kodu: " + code + ")");
        };
    }

    static String toRequestXml(String orderNo, Amount amount) {
        String formattedAmount = amount.toLiraText(',');
        return "<sale><orderId>" + orderNo + "</orderId><amount>" + formattedAmount
                + "</amount><currency>" + TRY_NUMERIC_CODE + "</currency></sale>";
    }

    private static String valueOf(String xml, String tag) {
        String open = "<" + tag + ">";
        int start = xml.indexOf(open) + open.length();
        return xml.substring(start, xml.indexOf("</" + tag + ">", start));
    }
}
