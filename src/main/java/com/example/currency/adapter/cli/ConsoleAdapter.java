package com.example.currency.adapter.cli;

import com.example.currency.domain.model.Currency;
import com.example.currency.domain.model.Money;
import com.example.currency.domain.service.CurrencyConversionService;

import java.math.BigDecimal;
import java.util.Scanner;

public class ConsoleAdapter {

    private final CurrencyConversionService service;

    public ConsoleAdapter(CurrencyConversionService service) {
        this.service = service;
    }

    public void run() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("💱 Conversor de Monedas - Precisión: 2 decimales");
        System.out.println("Monedas soportadas: USD, EUR, ARS, BRL, MXN, CLP, COP, PEN, UYU, PYG, BOB, VES, CRC, DOP, GTQ, HNL, NIO, GBP, JPY");
        System.out.println("Ejemplo: 100 USD EUR");
        System.out.println("Escribe 'exit' para salir\n");

        while (true) {
            System.out.print("> ");
            String line = scanner.nextLine().trim();
            if ("exit".equalsIgnoreCase(line)) break;

            try {
                String[] parts = line.split("\\s+");
                if (parts.length != 3) {
                    System.out.println("Formato: <monto> <moneda_origen> <moneda_destino>");
                    continue;
                }

                BigDecimal amount = new BigDecimal(parts[0]);
                // ✅ CORRECTO: usa Currency directamente
                Currency from = Currency.valueOf(parts[1].toUpperCase());
                Currency to = Currency.valueOf(parts[2].toUpperCase());

                Money source = new Money(amount, from);
                Money result = service.convert(source, to);

                System.out.printf("✅ %.2f %s = %.2f %s%n",
                        source.amount(), source.currency(),
                        result.amount(), result.currency());

            } catch (IllegalArgumentException e) {
                System.out.println("❌ Moneda no válida. Usa códigos como USD, ARS, BRL, etc.");
            } catch (Exception e) {
                System.out.println("❌ Error: " + e.getMessage());
            }
        }
        scanner.close();
        System.out.println("¡Hasta luego!");
    }
}
