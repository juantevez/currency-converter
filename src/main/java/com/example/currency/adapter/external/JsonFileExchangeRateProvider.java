package com.example.currency.adapter.external;

import com.example.currency.domain.model.Currency;
import com.example.currency.domain.model.Money;
import com.example.currency.domain.port.ExchangeRateProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class JsonFileExchangeRateProvider implements ExchangeRateProvider {

    private static final Logger logger = LoggerFactory.getLogger(JsonFileExchangeRateProvider.class);

    private final Path jsonFilePath;
    private volatile ExchangeRatesData currentData;
    private final Map<Money.CurrencyPair, BigDecimal> computedRates = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;

    public JsonFileExchangeRateProvider(String jsonFilePath) {
        this.jsonFilePath = Path.of(jsonFilePath);
        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .configure(com.fasterxml.jackson.databind.DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS, true);

        logger.info("🔧 Inicializando JsonFileExchangeRateProvider con archivo: {}", jsonFilePath);
        reloadRates();
    }

    public void reloadRates() {
        try {
            logger.info("📁 Verificando existencia del archivo: {}", jsonFilePath);

            if (!Files.exists(jsonFilePath)) {
                logger.error("❌ El archivo no existe: {}", jsonFilePath);
                throw new RuntimeException("Archivo no encontrado: " + jsonFilePath);
            }

            logger.info("📖 Leyendo archivo JSON...");
            String content = Files.readString(jsonFilePath);
            logger.debug("📄 Contenido del archivo (primeros 200 chars): {}",
                    content.length() > 200 ? content.substring(0, 200) + "..." : content);

            ExchangeRatesData data = objectMapper.readValue(jsonFilePath.toFile(), ExchangeRatesData.class);
            this.currentData = data;
            this.computedRates.clear();

            logger.info("✅ Archivo cargado exitosamente");
            logger.info("🏦 Moneda base: {}", data.getBase());
            logger.info("📅 Fecha: {}", data.getDate());
            logger.info("💱 Tasas cargadas: {}", data.getRates().size());

            // Log de algunas tasas importantes para debugging
            if (data.getRates().containsKey("ARS")) {
                logger.info("🇦🇷 Tasa USD->ARS: {}", data.getRates().get("ARS"));
            }
            if (data.getRates().containsKey("EUR")) {
                logger.info("🇪🇺 Tasa USD->EUR: {}", data.getRates().get("EUR"));
            }

        } catch (IOException e) {
            logger.error("❌ Error al cargar el archivo de tasas: {}", jsonFilePath, e);
            throw new RuntimeException("No se pudo cargar el archivo de tasas: " + jsonFilePath, e);
        }
    }

    @Override
    public BigDecimal getRate(Money.CurrencyPair pair) {
        logger.debug("🔍 Solicitando tasa para: {} -> {}", pair.from(), pair.to());

        if (pair.from().equals(pair.to())) {
            logger.debug("↩️ Misma moneda, retornando 1.0");
            return BigDecimal.ONE;
        }

        // Clave para caché
        Money.CurrencyPair key = pair;
        BigDecimal rate = computedRates.computeIfAbsent(key, k -> computeRate(k));

        logger.debug("💰 Tasa calculada {} -> {}: {}", pair.from(), pair.to(), rate);
        return rate;
    }

    private BigDecimal computeRate(Money.CurrencyPair pair) {
        ExchangeRatesData data = this.currentData;
        if (data == null) {
            logger.warn("⚠️ No hay datos cargados, retornando 1.0");
            return BigDecimal.ONE;
        }

        String base = data.getBase();
        Currency from = pair.from();
        Currency to = pair.to();

        logger.debug("🧮 Calculando tasa: {} -> {} (base: {})", from, to, base);

        // Caso 1: ambas monedas son la base → no debería pasar
        if (from.name().equals(base) && to.name().equals(base)) {
            logger.debug("📌 Ambas son la moneda base");
            return BigDecimal.ONE;
        }

        // Caso 2: from es la base → usar tasa directa
        if (from.name().equals(base)) {
            BigDecimal rateTo = data.getRateFor(to);
            logger.debug("📈 From es base, tasa directa para {}: {}", to, rateTo);
            return rateTo != null ? rateTo : BigDecimal.ONE;
        }

        // Caso 3: to es la base → usar inversa de from
        if (to.name().equals(base)) {
            BigDecimal rateFrom = data.getRateFor(from);
            logger.debug("📉 To es base, tasa de {} para invertir: {}", from, rateFrom);
            if (rateFrom != null && rateFrom.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal inverse = BigDecimal.ONE.divide(rateFrom, 10, RoundingMode.HALF_EVEN)
                        .setScale(6, RoundingMode.HALF_EVEN);
                logger.debug("🔄 Tasa inversa calculada: {}", inverse);
                return inverse;
            }
            return BigDecimal.ONE;
        }

        // Caso 4: ninguna es la base → convertir via base: from → base → to
        BigDecimal rateFrom = data.getRateFor(from);
        BigDecimal rateTo = data.getRateFor(to);

        logger.debug("🔀 Conversión vía base - rateFrom({}): {}, rateTo({}): {}",
                from, rateFrom, to, rateTo);

        if (rateFrom != null && rateTo != null && rateFrom.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal inverseFrom = BigDecimal.ONE.divide(rateFrom, 10, RoundingMode.HALF_EVEN);
            BigDecimal result = inverseFrom.multiply(rateTo).setScale(6, RoundingMode.HALF_EVEN);
            logger.debug("⚡ Tasa final calculada vía base: {}", result);
            return result;
        }

        logger.warn("⚠️ No se pudo calcular la tasa, retornando 1.0");
        return BigDecimal.ONE;
    }

    // Método para debugging
    public void printCurrentData() {
        if (currentData != null) {
            logger.info("=== DATOS ACTUALES ===");
            logger.info("Base: {}", currentData.getBase());
            logger.info("Fecha: {}", currentData.getDate());
            logger.info("Tasas disponibles:");
            currentData.getRates().forEach((currency, rate) ->
                    logger.info("  {} = {}", currency, rate));
            logger.info("======================");
        } else {
            logger.error("❌ No hay datos cargados");
        }
    }
}