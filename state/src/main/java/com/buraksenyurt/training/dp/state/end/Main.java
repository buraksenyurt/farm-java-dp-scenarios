package com.buraksenyurt.training.dp.state.end;

/*
    State sonrası: her durumun kuralları kendi sınıfında.

    Fark nedir? begin paketinde Order dört metotta aynı switch bloğunu taşıyordu.
    Burada Order yalnızca o anki OrderState nesnesine delegasyon yapıyor.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("State sonrası: her durumun kuralları ayrı bir sınıfta.");
        System.out.println();

        Order order = new Order("ORD-1001");
        order.pay();
        order.ship();
        order.deliver();
        System.out.println(order.getOrderNo() + " -> " + order.getStatus() + " " + order.getHistory());

        Order cancelled = new Order("ORD-1002");
        cancelled.pay();
        cancelled.cancel();
        System.out.println(cancelled.getOrderNo() + " -> " + cancelled.getStatus() + " " + cancelled.getHistory());

        Order invalid = new Order("ORD-1003");
        try {
            invalid.ship();
        } catch (IllegalStateException e) {
            System.out.println(invalid.getOrderNo() + " -> geçersiz geçiş: " + e.getMessage());
        }
    }
}
