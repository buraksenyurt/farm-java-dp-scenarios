package com.buraksenyurt.training.dp.chain.end;

import com.buraksenyurt.training.dp.chain.common.AccountDirectory;

/*
    Zincirin kurulduğu yer. Kontrollerin sırası bir iş kararıdır ve yalnızca burada görünür:
    ucuz ve dış kaynağa gitmeyen kontroller önce, pahalı olanlar (servis / veritabanı çağrısı) sonra.
 */
public final class TransferChecks {

    private static final double DAILY_LIMIT = 100_000;

    private TransferChecks() {
    }

    // begin paketindeki validate metoduyla aynı kontroller, aynı sırada.
    public static TransferCheck standard(AccountDirectory accounts) {
        return chain(
                new RequestFormatCheck(),
                new BlacklistCheck(accounts),
                new BalanceCheck(accounts),
                new DailyLimitCheck(accounts, DAILY_LIMIT),
                new DescriptionRequiredCheck());
    }

    // Şube (gişe) kanalı: günlük limit uygulanmaz, ama açıklama zorunluluğu kanaldan bağımsız bir kuraldır.
    public static TransferCheck branch(AccountDirectory accounts) {
        return chain(
                new RequestFormatCheck(),
                new BlacklistCheck(accounts),
                new BalanceCheck(accounts),
                new DescriptionRequiredCheck());
    }

    // Verilen halkaları sırayla birbirine bağlar ve zincirin ilk halkasını döner.
    public static TransferCheck chain(TransferCheck first, TransferCheck... rest) {
        TransferCheck current = first;
        for (TransferCheck next : rest) {
            current = current.linkWith(next);
        }
        return first;
    }
}
