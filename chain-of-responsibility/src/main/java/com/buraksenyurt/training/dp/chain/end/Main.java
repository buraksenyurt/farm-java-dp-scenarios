package com.buraksenyurt.training.dp.chain.end;

import static com.buraksenyurt.training.dp.chain.common.AccountDirectory.ALICE;
import static com.buraksenyurt.training.dp.chain.common.AccountDirectory.BOB;
import static com.buraksenyurt.training.dp.chain.common.AccountDirectory.SUSPICIOUS;

import java.util.List;

import com.buraksenyurt.training.dp.chain.common.AccountDirectory;
import com.buraksenyurt.training.dp.chain.common.TransferRequest;

/*
    Chain of Responsibility sonrası: her kontrol ayrı bir halka.

    Fark nedir? begin paketinde 9 seviye iç içe if vardı.
    Burada her kural kendi sınıfında, sıra ise TransferChecks.standard içinde tek bakışta okunuyor.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("Chain of Responsibility sonrası: her kontrol zincirin ayrı bir halkası.");
        System.out.println();

        AccountDirectory accounts = AccountDirectory.sample();
        TransferService service = new TransferService(TransferChecks.standard(accounts));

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

        // Aynı halkalarla farklı bir zincir: şube (gişe) kanalında günlük limit uygulanmıyor.
        System.out.println();
        System.out.println("Şube kanalı zinciri (günlük limit kontrolü yok):");
        TransferService branchTransfers = new TransferService(TransferChecks.branch(accounts));
        List<TransferRequest> atBranch = List.of(
                new TransferRequest(ALICE, BOB, 45_000, ""),
                new TransferRequest(ALICE, BOB, 50_000, ""),
                new TransferRequest(ALICE, BOB, 50_000, "Ev kaporası"));
        for (TransferRequest request : atBranch) {
            System.out.printf("  %,10.2f TL -> %s%n", request.amount(), branchTransfers.validate(request).reason());
        }
    }
}
