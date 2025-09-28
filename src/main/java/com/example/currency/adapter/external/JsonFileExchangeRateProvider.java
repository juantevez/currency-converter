package com.example.currency.adapter.external;

import com.example.currency.domain.model.Currency;
import com.example.currency.domain.model.Money;
import com.example.currency.domain.port.ExchangeRateProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class JsonFileExchangeRateProvider implements ExchangeRateProvider {

    private final Path jsonFilePath;
    private volatile ExchangeRatesData currentData;
    private final Map<Money.CurrencyPair, BigDecimal> computedRates = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;

    public JsonFileExchangeRateProvider(String jsonFilePath) {
        this.jsonFilePath = Path.of(jsonFilePath);
        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .configure(com.fasterxml.jackson.databind.DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS, true);
        reloadRates();
    }

    public void reloadRates() {
        try {
            ExchangeRatesData data = objectMapper.readValue(jsonFilePath.toFile(), ExchangeRatesData.class);
            this.currentData = data;
            this.computedRates.clear();
        } catch (IOException e) {
            throw new RuntimeException("No se pudo cargar el archivo de tasas: " + jsonFilePath, e);
        }
    }

    @Override
    public BigDecimal getRate(Money.CurrencyPair pair) {
        if (pair.from().equals(pair.to())) {
            return BigDecimal.ONE;
        }

        // Clave para caché
        Money.CurrencyPair key = pair;
        return computedRates.computeIfAbsent(key, k -> computeRate(k));
    }

    private BigDecimal computeRate(Money.CurrencyPair pair) {
        ExchangeRatesData data = this.currentData;
        if (data == null) return BigDecimal.ONE;

        String base = data.getBase();
        Currency from = pair.from();
        Currency to = pair.to();

        // Caso 1: ambas monedas son la base → no debería pasar
        if (from.name().equals(base) && to.name().equals(base)) {
            return BigDecimal.ONE;
        }

        // Caso 2: from es la base → usar tasa directa
        if (from.name().equals(base)) {
            BigDecimal rateTo = data.getRateFor(to);
            return rateTo != null ? rateTo : BigDecimal.ONE;
        }

        // Caso 3: to es la base → usar inversa de from
        if (to.name().equals(base)) {
            BigDecimal rateFrom = data.getRateFor(from);
            if (rateFrom != null && rateFrom.compareTo(BigDecimal.ZERO) > 0) {
                return BigDecimal.ONE.divide(rateFrom, 10, RoundingMode.HALF_EVEN)
                        .setScale(6, RoundingMode.HALF_EVEN);
            }
            return BigDecimal.ONE;
        }

        // Caso 4: ninguna es la base → convertir via base: from → base → to
        BigDecimal rateFrom = data.getRateFor(from);
        BigDecimal rateTo = data.getRateFor(to);
        if (rateFrom != null && rateTo != null && rateFrom.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal inverseFrom = BigDecimal.ONE.divide(rateFrom, 10, RoundingMode.HALF_EVEN);
            return inverseFrom.multiply(rateTo).setScale(6, RoundingMode.HALF_EVEN);
        }

        return BigDecimal.ONE;
    }
}
