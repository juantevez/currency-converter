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

    // 🔧 MÉTODO CORREGIDO: usar currency.name() para obtener el código
    public BigDecimal getRateFor(Currency currency) {
        String currencyCode = currency.name(); // USD, ARS, etc.
        BigDecimal rate = rates.get(currencyCode);

        // 🐛 LOGGING para debugging
        System.out.println(String.format("🔍 Buscando tasa para %s (%s): %s",
                currency, currencyCode, rate));
        System.out.println(String.format("📋 Tasas disponibles: %s", rates.keySet()));

        return rate;
    }

    // Método adicional para debugging
    public void printAllRates() {
        System.out.println("=== TODAS LAS TASAS ===");
        System.out.println("Base: " + base);
        System.out.println("Fecha: " + date);
        rates.forEach((currency, rate) ->
                System.out.println(String.format("  %s = %s", currency, rate)));
        System.out.println("=====================");
    }
}