#!/bin/bash
set -e

echo "📦 Compilando el conversor de monedas..."
mkdir -p currency-converter/out
javac -d currency-converter/out $PROJECT_DIR/src/main/java/com/example/currency/**/*.java

echo "🚀 Ejecutando..."
java -cp currency-converter/out com.example.currency.CurrencyConverterApplication

