package com.buraksenyurt.training.dp.chain.end;

import static com.buraksenyurt.training.dp.chain.common.AccountDirectory.ALICE;
import static com.buraksenyurt.training.dp.chain.common.AccountDirectory.BOB;
import static com.buraksenyurt.training.dp.chain.common.AccountDirectory.SUSPICIOUS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.buraksenyurt.training.dp.chain.common.AccountDirectory;
import com.buraksenyurt.training.dp.chain.common.TransferRequest;
import com.buraksenyurt.training.dp.chain.common.TransferResult;

class TransferCheckChainTest {

    private final AccountDirectory accounts = AccountDirectory.sample();

    // Refactoring davranışı değiştirmemeli: begin ve end aynı talebe aynı cevabı vermeli.
    @Test
    void sameResultsAsBeginVersion() {
        var legacy = new com.buraksenyurt.training.dp.chain.begin.TransferService(accounts);
        var service = new TransferService(TransferChecks.standard(accounts));
        List<TransferRequest> requests = List.of(
                new TransferRequest(ALICE, BOB, 2_500, "Kira"),
                new TransferRequest(null, BOB, 100, ""),
                new TransferRequest(ALICE, "TR123", 100, ""),
                new TransferRequest(ALICE, ALICE, 100, ""),
                new TransferRequest(ALICE, BOB, -5, ""),
                new TransferRequest(ALICE, BOB, Double.NaN, ""),
                new TransferRequest(ALICE, BOB, Double.POSITIVE_INFINITY, ""),
                new TransferRequest(ALICE, SUSPICIOUS, 100, ""),
                new TransferRequest(BOB, ALICE, 5_000, ""),
                new TransferRequest(ALICE, BOB, 45_000, "Araç alımı"),
                new TransferRequest(ALICE, BOB, 40_000, ""));

        for (TransferRequest request : requests) {
            assertEquals(legacy.validate(request), service.validate(request));
        }
    }

    // "amount <= 0" yazılsaydı NaN tutar bütün zinciri geçip onaylanırdı.
    @Test
    void nanAmountIsRejected() {
        TransferResult result = TransferChecks.standard(accounts)
                .check(new TransferRequest(ALICE, BOB, Double.NaN, ""));

        assertFalse(result.approved());
        assertEquals("Tutar sıfırdan büyük olmalı", result.reason());
    }

    // Şube zinciri günlük limiti uygulamaz ama açıklama zorunluluğunu korur.
    @Test
    void branchChainSkipsDailyLimitButKeepsDescriptionRule() {
        TransferService branch = new TransferService(TransferChecks.branch(accounts));

        assertTrue(branch.validate(new TransferRequest(ALICE, BOB, 49_999, "")).approved());
        assertEquals("50.000 TL ve üzeri transferlerde açıklama zorunludur",
                branch.validate(new TransferRequest(ALICE, BOB, 50_000, "")).reason());
        assertTrue(branch.validate(new TransferRequest(ALICE, BOB, 50_000, "Ev kaporası")).approved());
    }

    // Bir halka tek başına test edilebilir.
    @Test
    void descriptionIsRequiredOnlyForHighAmounts() {
        TransferCheck check = new DescriptionRequiredCheck();

        assertTrue(check.check(new TransferRequest(ALICE, BOB, 49_999, "")).approved());
        assertFalse(check.check(new TransferRequest(ALICE, BOB, 50_000, " ")).approved());
        assertTrue(check.check(new TransferRequest(ALICE, BOB, 50_000, "Ev kaporası")).approved());
    }

    // Ret veren halkadan sonrakiler hiç çalışmaz (pahalı kontroller boşuna yapılmaz).
    @Test
    void chainStopsAtFirstRejection() {
        List<String> visited = new ArrayList<>();
        TransferCheck chain = TransferChecks.chain(
                recording("format", visited, Optional.empty()),
                recording("blacklist", visited, Optional.of("Alıcı hesap kara listede")),
                recording("balance", visited, Optional.empty()));

        TransferResult result = chain.check(new TransferRequest(ALICE, BOB, 100, ""));

        assertFalse(result.approved());
        assertEquals("Alıcı hesap kara listede", result.reason());
        assertEquals(List.of("format", "blacklist"), visited);
    }

    // Yeni bir kural mevcut halkalara dokunmadan zincire eklenebilir.
    @Test
    void newCheckCanBeAddedWithoutTouchingExistingOnes() {
        TransferCheck weekendLimit = new TransferCheck() {
            @Override
            protected Optional<String> verify(TransferRequest request) {
                return request.amount() > 10_000
                        ? Optional.of("Hafta sonu en fazla 10.000 TL gönderilebilir")
                        : Optional.empty();
            }
        };
        TransferCheck chain = TransferChecks.chain(
                new RequestFormatCheck(), new BalanceCheck(accounts), weekendLimit);

        assertTrue(chain.check(new TransferRequest(ALICE, BOB, 9_000, "")).approved());
        assertEquals("Hafta sonu en fazla 10.000 TL gönderilebilir",
                chain.check(new TransferRequest(ALICE, BOB, 12_000, "")).reason());
    }

    private static TransferCheck recording(String name, List<String> visited, Optional<String> outcome) {
        return new TransferCheck() {
            @Override
            protected Optional<String> verify(TransferRequest request) {
                visited.add(name);
                return outcome;
            }
        };
    }
}
