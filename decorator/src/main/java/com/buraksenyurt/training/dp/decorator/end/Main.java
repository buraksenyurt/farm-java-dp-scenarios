package com.buraksenyurt.training.dp.decorator.end;

import java.util.function.Consumer;

import com.buraksenyurt.training.dp.decorator.common.RemoteRateClient;

/*
    Decorator sonrası: her yetenek ayrı bir sınıf, hangilerinin hangi sırayla
    uygulanacağına nesneler oluşturulurken karar veriliyor.

    Fark nedir? begin paketinde boolean bayraklar ve tek bir büyük metot vardı.
    Burada bayrak yok; bir yeteneği istemiyorsak o katmanı hiç eklemiyoruz.

    Sıra önemlidir ve artık görünür bir tasarım kararıdır:
      Caching(Logging(Retrying(Remote)))  -> cache'ten dönen çağrılar loglanmaz
      Logging(Caching(Retrying(Remote)))  -> her çağrı loglanır, cache'ten gelse bile
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("Decorator sonrası: cache, log ve retry birbirini saran ayrı sınıflar.");
        System.out.println();

        Consumer<String> console = message -> System.out.println("  [LOG] " + message);

        // İlk iki çağrısı hata veren bir servis
        RemoteRateClient client = new RemoteRateClient(2);

        ExchangeRateProvider provider =
                new CachingRateProvider(
                        new LoggingRateProvider(
                                new RetryingRateProvider(
                                        new RemoteExchangeRateProvider(client), 3),
                                console));

        System.out.println("USD/TRY: " + provider.getRate("USD/TRY"));
        System.out.println("USD/TRY: " + provider.getRate("USD/TRY"));
        System.out.println("Uzak servise gidilme sayısı: " + client.getCallCount());

        // Aynı parçalar, farklı bir dizilim: raporlama modülü cache istemiyor ama log istiyor.
        System.out.println();
        System.out.println("Sadece loglanan, cache'siz sağlayıcı:");
        ExchangeRateProvider reporting = new LoggingRateProvider(new RemoteExchangeRateProvider(client), console);
        System.out.println("EUR/TRY: " + reporting.getRate("EUR/TRY"));
    }
}
