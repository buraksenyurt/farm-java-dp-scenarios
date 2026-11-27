package com.buraksenyurt.training.dp.chain.begin;

import com.buraksenyurt.training.dp.chain.common.AccountDirectory;
import com.buraksenyurt.training.dp.chain.common.TransferRequest;
import com.buraksenyurt.training.dp.chain.common.TransferResult;

/*
    Sorun: Tüm transfer kontrolleri tek bir metotta, iç içe if blokları halinde ("arrow code").

    - Her yeni iç içe if, cognitive complexity değerini bir öncekinden daha fazla artırır
      (iç içelik seviyesi kadar ek puan). Bu metot 9 seviye derinliğe iniyor.
    - Bir kontrolün ret mesajı, koşulundan onlarca satır aşağıdaki else bloğunda;
      hangi else'in hangi if'e ait olduğunu takip etmek zor.
    - Yeni bir kontrol (ör. MASAK bildirimi, mesai saati kontrolü) eklemek ya da
      kontrollerin sırasını değiştirmek tüm bloğu yeniden girintilemeyi gerektirir.
    - Kontroller tek tek test edilemez; kanal bazında (mobil, şube) farklı kontrol
      seti çalıştırmak için metodu kopyalamak gerekir.
 */
public class TransferService {

    private static final double DAILY_LIMIT = 100_000;
    private static final double DESCRIPTION_REQUIRED_OVER = 50_000;

    private final AccountDirectory accounts;

    public TransferService(AccountDirectory accounts) {
        this.accounts = accounts;
    }

    public TransferResult validate(TransferRequest request) {
        if (request.fromIban() != null && request.toIban() != null) {
            if (isValidIban(request.fromIban()) && isValidIban(request.toIban())) {
                if (!request.fromIban().equals(request.toIban())) {
                    if (request.amount() > 0) {
                        if (!accounts.isBlacklisted(request.toIban())) {
                            if (accounts.balanceOf(request.fromIban()) >= request.amount()) {
                                if (accounts.dailyTotalOf(request.fromIban()) + request.amount() <= DAILY_LIMIT) {
                                    if (request.amount() >= DESCRIPTION_REQUIRED_OVER) {
                                        if (request.description() == null || request.description().isBlank()) {
                                            return TransferResult.reject("50.000 TL ve üzeri transferlerde açıklama zorunludur");
                                        }
                                    }
                                    return TransferResult.approve();
                                } else {
                                    return TransferResult.reject("Günlük transfer limiti aşılıyor");
                                }
                            } else {
                                return TransferResult.reject("Yetersiz bakiye");
                            }
                        } else {
                            return TransferResult.reject("Alıcı hesap kara listede");
                        }
                    } else {
                        return TransferResult.reject("Tutar sıfırdan büyük olmalı");
                    }
                } else {
                    return TransferResult.reject("Gönderen ve alıcı hesap aynı olamaz");
                }
            } else {
                return TransferResult.reject("Geçersiz IBAN");
            }
        } else {
            return TransferResult.reject("Geçersiz IBAN");
        }
    }

    private boolean isValidIban(String iban) {
        return iban.startsWith("TR") && iban.length() == 26;
    }
}
