package com.buraksenyurt.training.dp.adapter.common.thirdparty;

/*
    Hayali bir bankanın yıllardır kullanılan POS kütüphanesi. Bu da "bize ait değil".

    Bu kütüphanenin kendine has kuralları:
      - İstek ve cevap XML metnidir.
      - Tutar virgüllü ondalık metin olarak beklenir ("1250,50").
      - Para birimi ISO sayısal koduyla verilir ("949" = TRY).
      - Cevap kodu "00" ise başarılı, "51" ise limit yetersiz.
 */
public class LegacyBankPos {

    private static final double LIMIT = 20_000;

    public String process(String xmlRequest) {
        String orderId = between(xmlRequest, "<orderId>", "</orderId>");
        double amount = Double.parseDouble(between(xmlRequest, "<amount>", "</amount>").replace(',', '.'));
        if (amount > LIMIT) {
            return "<result><code>51</code><auth></auth></result>";
        }
        return "<result><code>00</code><auth>BNK-" + orderId + "</auth></result>";
    }

    private static String between(String text, String open, String close) {
        int start = text.indexOf(open) + open.length();
        return text.substring(start, text.indexOf(close, start));
    }
}
