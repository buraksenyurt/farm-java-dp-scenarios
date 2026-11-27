package com.buraksenyurt.training.dp.chain.common;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/*
    Hesap bakiyeleri, kara liste ve günlük transfer toplamlarını tutan basit bir bellek içi kaynak.
    Gerçek bir projede bunlar ayrı servisler / repository'ler olurdu.
 */
public class AccountDirectory {

    public static final String ALICE = "TR100000000000000000000001";
    public static final String BOB = "TR100000000000000000000002";
    public static final String SUSPICIOUS = "TR100000000000000000000666";

    private final Map<String, Double> balances = new HashMap<>();
    private final Map<String, Double> dailyTotals = new HashMap<>();
    private final Set<String> blacklist = new HashSet<>();

    public static AccountDirectory sample() {
        AccountDirectory directory = new AccountDirectory();
        directory.addAccount(ALICE, 250_000);
        directory.addAccount(BOB, 1_200);
        directory.addAccount(SUSPICIOUS, 0);
        directory.addToBlacklist(SUSPICIOUS);
        directory.addDailyTotal(ALICE, 60_000);
        return directory;
    }

    public void addAccount(String iban, double balance) {
        balances.put(iban, balance);
    }

    public void addToBlacklist(String iban) {
        blacklist.add(iban);
    }

    public void addDailyTotal(String iban, double amount) {
        dailyTotals.merge(iban, amount, Double::sum);
    }

    public double balanceOf(String iban) {
        return balances.getOrDefault(iban, 0.0);
    }

    public double dailyTotalOf(String iban) {
        return dailyTotals.getOrDefault(iban, 0.0);
    }

    public boolean isBlacklisted(String iban) {
        return blacklist.contains(iban);
    }
}
