package com.buraksenyurt.training.dp.chain.begin;

import static com.buraksenyurt.training.dp.chain.common.AccountDirectory.ALICE;
import static com.buraksenyurt.training.dp.chain.common.AccountDirectory.BOB;
import static com.buraksenyurt.training.dp.chain.common.AccountDirectory.SUSPICIOUS;

import java.util.List;

import com.buraksenyurt.training.dp.chain.common.AccountDirectory;
import com.buraksenyurt.training.dp.chain.common.TransferRequest;

public class Main {

    public static void main(String[] args) {
        System.out.println("Chain of Responsibility öncesi: tüm kontroller iç içe if blokları halinde.");
        System.out.println("TransferService.validate metodunu inceleyin...");
        System.out.println();

        TransferService service = new TransferService(AccountDirectory.sample());

        List<TransferRequest> requests = List.of(
                new TransferRequest(ALICE, BOB, 2_500, "Kira"),
                new TransferRequest(ALICE, "TR123", 100, "Hatalı IBAN"),
                new TransferRequest(ALICE, SUSPICIOUS, 100, "Kara liste"),
                new TransferRequest(BOB, ALICE, 5_000, "Yetersiz bakiye"),
                new TransferRequest(ALICE, BOB, 45_000, "Günlük limit"),
                new TransferRequest(ALICE, BOB, 0, "Sıfır tutar"));

        for (TransferRequest request : requests) {
            System.out.printf("  %,10.2f TL -> %s%n", request.amount(), service.validate(request).reason());
        }
    }
}
