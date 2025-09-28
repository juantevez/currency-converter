#!/bin/bash

# Directorio de datos
DATA_DIR="data"
mkdir -p "$DATA_DIR"

# Fecha de hoy en formato YYYYMMDD
TODAY=$(date +%Y%m%d)
OUTPUT_FILE="$DATA_DIR/exchange_rates_$TODAY.json"

# URL de la API (usa una que devuelva el formato compatible)
API_URL="https://api.exchangerate-api.com/v4/latest/USD"

echo "📡 Descargando tasas del día $TODAY..."
curl -s "$API_URL" -o "$OUTPUT_FILE"

if [ -f "$OUTPUT_FILE" ]; then
    echo "✅ Tasas guardadas en $OUTPUT_FILE"

    # Opcional: crea un enlace simbólico al archivo actual
    ln -sf "exchange_rates_$TODAY.json" "$DATA_DIR/exchange_rates_current.json"
    echo "🔗 Creado enlace simbólico: exchange_rates_current.json"
else
    echo "❌ Error: no se pudo crear el archivo"
    exit 1
fi