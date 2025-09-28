package com.example.currency.domain.model;

/**
 * Monedas soportadas, usando códigos ISO 4217.
 * Incluye principales monedas de Latinoamérica.
 */
public enum Currency {
    // Monedas globales
    USD("Dólar estadounidense"),
    EUR("Euro"),
    GBP("Libra esterlina"),
    JPY("Yen japonés"),

    // 🇦🇷 Argentina
    ARS("Peso argentino"),

    // 🇧🇷 Brasil
    BRL("Real brasileño"),

    // 🇨🇱 Chile
    CLP("Peso chileno"),

    // 🇨🇴 Colombia
    COP("Peso colombiano"),

    // 🇲🇽 México
    MXN("Peso mexicano"),

    // 🇵🇪 Perú
    PEN("Sol peruano"),

    // 🇺🇾 Uruguay
    UYU("Peso uruguayo"),

    // 🇵🇾 Paraguay
    PYG("Guaraní"),

    // 🇧🇴 Bolivia
    BOB("Boliviano"),

    // 🇻🇪 Venezuela
    VES("Bolívar soberano"),

    // 🇨🇷 Costa Rica
    CRC("Colón costarricense"),

    // 🇩🇴 República Dominicana
    DOP("Peso dominicano"),

    // 🇬🇹 Guatemala
    GTQ("Quetzal"),

    // 🇭🇳 Honduras
    HNL("Lempira"),

    // 🇳🇮 Nicaragua
    NIO("Córdoba");
    
    private final String displayName;

    Currency(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return name() + " (" + displayName + ")";
    }
}
