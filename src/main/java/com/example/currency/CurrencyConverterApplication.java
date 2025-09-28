package com.example.currency;

import com.example.currency.adapter.external.JsonFileExchangeRateProvider;
import com.example.currency.domain.service.CurrencyConversionService;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.server.PWA; // ✅ Solo aquí
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@PWA(name = "Currency Converter", shortName = "Converter")
public class CurrencyConverterApplication implements AppShellConfigurator {
    private static final Logger logger = LoggerFactory.getLogger(CurrencyConverterApplication.class);
    public static void main(String[] args) {
        logger.info("main(String[] args");
        SpringApplication.run(CurrencyConverterApplication.class, args);
    }

    @Bean
    public CurrencyConversionService conversionService() {
        // Obtiene la ruta del proyecto actual
        logger.info("conversionService");
        String dataPath = System.getProperty("user.dir") + "/data/exchange_rates_current.json";
        logger.info("dataPath {} - ", dataPath);
        var rateProvider = new JsonFileExchangeRateProvider(dataPath);
        return new CurrencyConversionService(rateProvider);
    }
}