package com.buraksenyurt.training.dp.adapter.end;

import com.buraksenyurt.training.dp.adapter.common.PaymentResult;

/*
    Adapter: Elimizdeki bir sınıfın arayüzünü, istemcinin beklediği arayüze çevirir.

    Bu arayüz (target) uygulamamızın ihtiyacına göre, kendi dilimizle tasarlandı:
    tutar doğrulanmış bir Amount, sonuç PaymentResult. Sağlayıcıların kuruş / XML / hata kodu gibi
    detayları bu sınırın dışında kalır. Tutarın geçerli olduğuna adapter değil, Amount karar verir;
    böylece iki sağlayıcı aynı parasal değeri alır.

    Kurumsal mimarideki karşılıkları:
      - Hexagonal Architecture'da bu arayüz bir "port", uygulayan sınıflar "adapter"dır.
      - DDD'deki Anti-Corruption Layer aynı fikrin daha geniş kapsamlı halidir.
      - C# tarafında tipik örnek: farklı log kütüphanelerini ILogger arkasına alan provider'lar.

    Facade ile farkı: Facade karmaşık bir alt sistemi sadeleştirir (yeni bir arayüz tanımlar),
    Adapter ise var olan bir arayüzü beklenen başka bir arayüze dönüştürür.
 */
public interface PaymentGateway {

    PaymentResult charge(String orderNo, Amount amount);
}
