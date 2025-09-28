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
        BigDecimal rate = rateProvider.apply(new CurrencyPair(this.currency, targetCurrency));
        BigDecimal converted = this.amount.multiply(rate).setScale(SCALE, RoundingMode.HALF_EVEN);
        return new Money(converted, targetCurrency);
    }

    public record CurrencyPair(Currency from, Currency to) {}
}
