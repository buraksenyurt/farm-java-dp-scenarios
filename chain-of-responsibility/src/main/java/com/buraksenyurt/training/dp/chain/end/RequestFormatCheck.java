package com.buraksenyurt.training.dp.chain.end;

import java.util.Optional;

import com.buraksenyurt.training.dp.chain.common.TransferRequest;

// Hiçbir dış kaynağa ihtiyaç duymayan, talebin kendi içindeki tutarlılık kontrolleri.
public class RequestFormatCheck extends TransferCheck {

    @Override
    protected Optional<String> verify(TransferRequest request) {
        if (!isValidIban(request.fromIban()) || !isValidIban(request.toIban())) {
            return Optional.of("Geçersiz IBAN");
        }
        if (request.fromIban().equals(request.toIban())) {
            return Optional.of("Gönderen ve alıcı hesap aynı olamaz");
        }
        // Dikkat: "amount <= 0" yazmak NaN tutarı geçirir; NaN ile yapılan her karşılaştırma false döner.
        // begin paketindeki "amount > 0" koşulunun gerçek tersi "!(amount > 0)" ifadesidir.
        if (!(request.amount() > 0)) {
            return Optional.of("Tutar sıfırdan büyük olmalı");
        }
        return Optional.empty();
    }

    private boolean isValidIban(String iban) {
        return iban != null && iban.startsWith("TR") && iban.length() == 26;
    }
}
