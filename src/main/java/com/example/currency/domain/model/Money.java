package com.example.currency.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Money(BigDecimal amount, Currency currency) {

    public static final int SCALE = 2; // centésimas

    public Money {
        Objects.requireNonNull(amount);
        Objects.requireNonNull(currency);
        amount = amount.setScale(SCALE, RoundingMode.HALF_EVEN);
    }

    public Money add(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Currencies must match");
        }
        return new Money(this.amount.add(other.amount), this.currency);
    }

    public Money convertTo(Currency targetCurrency, java.util.function.Function<CurrencyPair, BigDecimal> rateProvider) {
        if (this.currency.equals(targetCurrency)) {
            return this;
        }

        // 🐛 AQUÍ ESTABA EL PROBLEMA: Crear el par correctamente
        CurrencyPair pair = new CurrencyPair(this.currency, targetCurrency);
        BigDecimal rate = rateProvider.apply(pair);

        // 🔧 LOGGING para debugging
        System.out.println(String.format("🔄 Convirtiendo: %.2f %s -> %s (tasa: %s)",
                this.amount, this.currency, targetCurrency, rate));

        // ✅ Aplicar la conversión: amount * rate
        BigDecimal converted = this.amount.multiply(rate).setScale(SCALE, RoundingMode.HALF_EVEN);

        System.out.println(String.format("✅ Resultado: %.2f %s", converted, targetCurrency));

        return new Money(converted, targetCurrency);
    }

    public record CurrencyPair(Currency from, Currency to) {
        @Override
        public String toString() {
            return from + " -> " + to;
        }
    }
}