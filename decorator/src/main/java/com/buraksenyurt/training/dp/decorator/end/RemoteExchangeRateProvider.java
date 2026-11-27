package com.buraksenyurt.training.dp.decorator.end;

import com.buraksenyurt.training.dp.decorator.common.RemoteRateClient;

// Asıl işi yapan bileşen (concrete component): yalnızca kuru getirir, başka hiçbir şey bilmez.
public class RemoteExchangeRateProvider implements ExchangeRateProvider {

    private final RemoteRateClient client;

    public RemoteExchangeRateProvider(RemoteRateClient client) {
        this.client = client;
    }

    @Override
    public double getRate(String currencyPair) {
        return client.fetch(currencyPair);
    }
}
