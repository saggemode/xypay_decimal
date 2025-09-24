package com.xypay.xypay.service;

import com.xypay.xypay.domain.Wallet;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

@Service
public class BalanceCacheService {

    // In-memory cache for balance data
    private final Map<String, String> balanceCache = new ConcurrentHashMap<>();

    private static final String BALANCE_PREFIX = "wallet:balance:";

    public void cacheBalance(Wallet wallet, BigDecimal balance) {
        String key = BALANCE_PREFIX + wallet.getAccountNumber();
        balanceCache.put(key, balance.toString());
    }

    public BigDecimal getCachedBalance(Wallet wallet) {
        String key = BALANCE_PREFIX + wallet.getAccountNumber();
        String balanceStr = balanceCache.get(key);
        return balanceStr != null ? new BigDecimal(balanceStr) : null;
    }

    public void evictBalance(Wallet wallet) {
        String key = BALANCE_PREFIX + wallet.getAccountNumber();
        balanceCache.remove(key);
    }
}