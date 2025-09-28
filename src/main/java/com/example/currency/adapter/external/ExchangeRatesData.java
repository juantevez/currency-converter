package com.example.currency.adapter.external;


import com.example.currency.domain.model.Currency;
import java.math.BigDecimal;
import java.util.Map;

public class ExchangeRatesData {
    private String base;
    private String date;
    private Map<String, BigDecimal> rates;

    // Getters
    public String getBase() { return base; }
    public String getDate() { return date; }
    public Map<String, BigDecimal> getRates() { return rates; }

    public BigDecimal getRateFor(Currency currency) {
        return rates.get(currency.name());
    }
}