package com.buraksenyurt.training.dp.adapter.begin;

public class Main {

    public static void main(String[] args) {
        System.out.println("Adapter öncesi: iş kodu her sağlayıcının API detayını doğrudan biliyor.");
        System.out.println("CheckoutService.pay metodunu inceleyin...");
        System.out.println();

        CheckoutService checkout = new CheckoutService();

        System.out.println("PAYFAST  149.90 TL -> " + checkout.pay("PAYFAST", "ORD-1", 149.90));
        System.out.println("BANKPOS 1250.50 TL -> " + checkout.pay("BANKPOS", "ORD-2", 1250.50));
        System.out.println("BANKPOS   25000 TL -> " + checkout.pay("BANKPOS", "ORD-3", 25_000));

        // Gizli hata: referansın sonundaki kuruş tutarına dikkat (1999 olmalıydı).
        System.out.println("PAYFAST   19.99 TL -> " + checkout.pay("PAYFAST", "ORD-4", 19.99));
    }
}
