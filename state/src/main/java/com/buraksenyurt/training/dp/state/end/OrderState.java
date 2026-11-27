package com.buraksenyurt.training.dp.state.end;

/*
    State: Nesnenin davranışı içinde bulunduğu duruma göre değişiyorsa,
    her durumu ayrı bir sınıf olarak modelleriz.

    Varsayılan (default) davranış "bu durumda bu işlem yapılamaz" şeklindedir.
    Her durum sınıfı yalnızca kendisi için geçerli olan işlemleri override eder.
    Böylece begin paketindeki 20 dalın büyük kısmı (geçersiz geçişler) tek bir yerde toplanır.

    Alternatifler:
      - Davranışı enum sabitlerine taşımak (enum + abstract metot). Durum sayısı az ve
        durumların kendi verisi yoksa en pratik çözümdür.
      - Geçiş tablosu: Map<OrderStatus, Set<OrderStatus>>. Sadece "hangi durumdan hangisine
        geçilebilir" bilgisi gerekiyorsa yeterlidir, duruma özgü iş kuralı taşıyamaz.
      - Büyük akışlarda Spring Statemachine gibi kütüphaneler (C# tarafında Stateless).
 */
public interface OrderState {

    String name();

    default void pay(Order order) {
        throw invalid("ödenemez");
    }

    default void ship(Order order) {
        throw invalid("kargoya verilemez");
    }

    default void deliver(Order order) {
        throw invalid("teslim edilemez");
    }

    default void cancel(Order order) {
        throw invalid("iptal edilemez");
    }

    private IllegalStateException invalid(String action) {
        return new IllegalStateException(name() + " durumundaki sipariş " + action);
    }
}
