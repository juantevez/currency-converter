package com.example.currency.adapter.external;

import com.example.currency.domain.model.Currency;
import com.example.currency.domain.model.Money;
import com.example.currency.domain.port.ExchangeRateProvider;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DailyUpdatingExchangeRateProvider implements ExchangeRateProvider {

    private volatile LocalDate lastUpdate = LocalDate.MIN;
    private final Map<Money.CurrencyPair, BigDecimal> currentRates = new ConcurrentHashMap<>();
    private final Object lock = new Object();

    private void fetchLatestRates() {
        currentRates.clear();
        // ✅ Usa Money.CurrencyPair (anidado) + Currency (directo)
        currentRates.put(new Money.CurrencyPair(Currency.USD, Currency.EUR), randomRate("0.92", "0.94"));
        currentRates.put(new Money.CurrencyPair(Currency.USD, Currency.ARS), randomRate("860.00", "880.00"));
        currentRates.put(new Money.CurrencyPair(Currency.USD, Currency.BRL), randomRate("5.10", "5.20"));
        currentRates.put(new Money.CurrencyPair(Currency.USD, Currency.MXN), randomRate("17.00", "17.40"));
        currentRates.put(new Money.CurrencyPair(Currency.USD, Currency.CLP), randomRate("940.00", "960.00"));
        // Agrega más según necesites
    }

    private BigDecimal randomRate(String min, String max) {
        double minD = new BigDecimal(min).doubleValue();
        double maxD = new BigDecimal(max).doubleValue();
        double random = minD + (Math.random() * (maxD - minD));
        return BigDecimal.valueOf(random).setScale(2, java.math.RoundingMode.HALF_EVEN);
    }

    @Override
    public BigDecimal getRate(Money.CurrencyPair pair) {
        LocalDate today = LocalDate.now();
        if (!lastUpdate.equals(today)) {
            synchronized (lock) {
                if (!lastUpdate.equals(today)) {
                    fetchLatestRates();
                    lastUpdate = today;
                }
            }
        }
        return currentRates.getOrDefault(pair, BigDecimal.ONE);
    }
}