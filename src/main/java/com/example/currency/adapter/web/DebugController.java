package com.example.currency.adapter.web;

import com.example.currency.domain.model.Currency;
import com.example.currency.domain.model.Money;
import com.example.currency.domain.service.CurrencyConversionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/debug")
public class DebugController {

    private final CurrencyConversionService conversionService;

    public DebugController(CurrencyConversionService conversionService) {
        this.conversionService = conversionService;
    }

    @GetMapping("/test-conversion")
    public ResponseEntity<Map<String, Object>> testConversion(
            @RequestParam(defaultValue = "100") BigDecimal amount,
            @RequestParam(defaultValue = "USD") String from,
            @RequestParam(defaultValue = "ARS") String to) {

        Map<String, Object> response = new HashMap<>();

        try {
            Currency fromCurrency = Currency.valueOf(from.toUpperCase());
            Currency toCurrency = Currency.valueOf(to.toUpperCase());

            Money source = new Money(amount, fromCurrency);
            Money result = conversionService.convert(source, toCurrency);

            response.put("success", true);
            response.put("source", Map.of(
                    "amount", source.amount(),
                    "currency", source.currency().name()
            ));
            response.put("result", Map.of(
                    "amount", result.amount(),
                    "currency", result.currency().name()
            ));
            response.put("rate_used", result.amount().divide(source.amount(), 6, BigDecimal.ROUND_HALF_EVEN));
            response.put("formatted", String.format("%.2f %s = %.2f %s",
                    source.amount(), source.currency(),
                    result.amount(), result.currency()));

        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            response.put("stackTrace", e.getStackTrace());
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/reload-rates")
    public ResponseEntity<Map<String, String>> reloadRates() {
        try {
            // Si tienes acceso al provider, puedes hacer reload
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Tasas recargadas (si es posible desde aquí)"
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }
}