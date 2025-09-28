package com.example.currency.domain.port;

import com.example.currency.domain.model.Money;
import java.math.BigDecimal;

@FunctionalInterface
public interface ExchangeRateProvider {
    BigDecimal getRate(Money.CurrencyPair pair);
}
