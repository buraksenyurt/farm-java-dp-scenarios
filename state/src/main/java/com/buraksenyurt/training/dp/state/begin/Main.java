package com.buraksenyurt.training.dp.state.begin;

public class Main {

    public static void main(String[] args) {
        System.out.println("State öncesi: her davranış aynı switch bloğunu tekrar ediyor.");
        System.out.println("Order sınıfındaki pay/ship/deliver/cancel metotlarını inceleyin...");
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
