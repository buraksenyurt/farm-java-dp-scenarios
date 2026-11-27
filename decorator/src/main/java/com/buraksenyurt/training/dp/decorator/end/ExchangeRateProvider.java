package com.buraksenyurt.training.dp.decorator.end;

/*
    Decorator: Bir nesneye, arayüzünü değiştirmeden ve kalıtım kullanmadan yeni yetenekler ekler.

    Hem asıl işi yapan sınıf (RemoteExchangeRateProvider) hem de onu saran
    dekoratörler (Caching, Logging, Retrying) bu arayüzü uygular.
    İstemci, karşısındakinin "çıplak" servis mi yoksa üç kat sarılmış hali mi olduğunu bilmez.

    Tanıdık örnekler:
      - Java: new BufferedReader(new InputStreamReader(new FileInputStream(...)))
      - C#: new GZipStream(new BufferedStream(new FileStream(...))), HttpClient DelegatingHandler zinciri,
            DI tarafında Scrutor'ın services.Decorate<,>() metodu
      - Jakarta EE: CDI @Decorator ve @Interceptor (aynı fikrin container tarafından yönetilen hali)
 */
public interface ExchangeRateProvider {

    double getRate(String currencyPair);
}
