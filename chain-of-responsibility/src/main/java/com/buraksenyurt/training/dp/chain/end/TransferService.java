package com.buraksenyurt.training.dp.chain.end;

import com.buraksenyurt.training.dp.chain.common.TransferRequest;
import com.buraksenyurt.training.dp.chain.common.TransferResult;

/*
    Servis artık hangi kontrollerin, hangi sırayla çalıştığını bilmiyor;
    yalnızca zincirin ilk halkasını tanıyor.
    Mobil kanal, şube kanalı ya da kurumsal müşteri için farklı zincirler verilebilir.
 */
public class TransferService {

    private final TransferCheck firstCheck;

    public TransferService(TransferCheck firstCheck) {
        this.firstCheck = firstCheck;
    }

    public TransferResult validate(TransferRequest request) {
        return firstCheck.check(request);
    }
}
