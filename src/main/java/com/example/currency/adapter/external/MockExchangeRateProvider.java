package com.example.currency.adapter.external;

import com.example.currency.domain.model.Currency;
import com.example.currency.domain.model.Money;
import com.example.currency.domain.port.ExchangeRateProvider;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MockExchangeRateProvider implements ExchangeRateProvider {

    private final Map<Money.CurrencyPair, BigDecimal> rates = new ConcurrentHashMap<>();

    public MockExchangeRateProvider() {
        // Tasas base: USD como referencia
        rates.put(new Money.CurrencyPair(Currency.USD, Currency.EUR), new BigDecimal("0.93"));
        rates.put(new Money.CurrencyPair(Currency.USD, Currency.GBP), new BigDecimal("0.79"));
        rates.put(new Money.CurrencyPair(Currency.USD, Currency.ARS), new BigDecimal("1350.80"));
        rates.put(new Money.CurrencyPair(Currency.USD, Currency.BRL), new BigDecimal("5.15"));
        rates.put(new Money.CurrencyPair(Currency.USD, Currency.MXN), new BigDecimal("17.20"));
        rates.put(new Money.CurrencyPair(Currency.USD, Currency.CLP), new BigDecimal("950.00"));
        rates.put(new Money.CurrencyPair(Currency.USD, Currency.COP), new BigDecimal("4100.00"));
        rates.put(new Money.CurrencyPair(Currency.USD, Currency.PEN), new BigDecimal("3.80"));
        rates.put(new Money.CurrencyPair(Currency.USD, Currency.UYU), new BigDecimal("38.50"));
        rates.put(new Money.CurrencyPair(Currency.USD, Currency.PYG), new BigDecimal("7500.00"));
        rates.put(new Money.CurrencyPair(Currency.USD, Currency.BOB), new BigDecimal("6.90"));
        rates.put(new Money.CurrencyPair(Currency.USD, Currency.VES), new BigDecimal("36.00"));
        rates.put(new Money.CurrencyPair(Currency.USD, Currency.CRC), new BigDecimal("520.00"));
        rates.put(new Money.CurrencyPair(Currency.USD, Currency.DOP), new BigDecimal("58.00"));
        rates.put(new Money.CurrencyPair(Currency.USD, Currency.GTQ), new BigDecimal("7.80"));
        rates.put(new Money.CurrencyPair(Currency.USD, Currency.HNL), new BigDecimal("24.70"));
        rates.put(new Money.CurrencyPair(Currency.USD, Currency.NIO), new BigDecimal("36.50"));

        // Inversas aproximadas (solo algunas para ejemplo)
        rates.put(new Money.CurrencyPair(Currency.EUR, Currency.USD), new BigDecimal("1350.80"));
        rates.put(new Money.CurrencyPair(Currency.ARS, Currency.USD), new BigDecimal("0.0007403"));
    }

    @Override
    public BigDecimal getRate(Money.CurrencyPair pair) {
        // Primero, intenta encontrar la tasa directa
        BigDecimal rate = rates.get(pair);
        if (rate != null) {
            return rate;
        }

        // Si no, intenta usar la tasa inversa (from ↔ to)
        Money.CurrencyPair inverse = new Money.CurrencyPair(pair.to(), pair.from());
        BigDecimal inverseRate = rates.get(inverse);
        if (inverseRate != null && inverseRate.compareTo(BigDecimal.ZERO) > 0) {
            return BigDecimal.ONE.divide(inverseRate, 10, RoundingMode.HALF_EVEN)
                    .setScale(6, RoundingMode.HALF_EVEN);
        }

        // Si nada funciona, devuelve 1 (último recurso)
        return BigDecimal.ONE;
    }

    public void updateRate(Money.CurrencyPair pair, BigDecimal rate) {
        rates.put(pair, rate);
    }
}