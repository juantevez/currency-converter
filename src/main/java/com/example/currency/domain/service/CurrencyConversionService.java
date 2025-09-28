package com.example.currency.domain.service;

import com.example.currency.domain.model.Money;
import com.example.currency.domain.model.Currency; // 👈 Opcional (mismo paquete), pero claro
import com.example.currency.domain.port.ExchangeRateProvider;

public class CurrencyConversionService {

    private final ExchangeRateProvider rateProvider;

    public CurrencyConversionService(ExchangeRateProvider rateProvider) {
        this.rateProvider = rateProvider;
    }

    // ✅ CORRECTO: usa 'Currency', no 'Money.Currency'
    public Money convert(Money source, Currency targetCurrency) {
        return source.convertTo(targetCurrency, rateProvider::getRate);
    }
}