package com.buraksenyurt.training.dp.decorator.begin;

import com.buraksenyurt.training.dp.decorator.common.RemoteRateClient;

public class Main {

    public static void main(String[] args) {
        System.out.println("Decorator öncesi: cache, log ve retry tek metodun içinde, bayraklarla yönetiliyor.");
        System.out.println("ExchangeRateService.getRate metodunu inceleyin...");
        System.out.println();

        // İlk iki çağrısı hata veren bir servis
        RemoteRateClient client = new RemoteRateClient(2);
        ExchangeRateService service = new ExchangeRateService(client, true, true, 3);

        System.out.println("USD/TRY: " + service.getRate("USD/TRY"));
        System.out.println("USD/TRY: " + service.getRate("USD/TRY"));
        System.out.println("Uzak servise gidilme sayısı: " + client.getCallCount());
    }
}
