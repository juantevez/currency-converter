package com.example.currency.adapter.web;

import com.example.currency.domain.model.Currency;
import com.example.currency.domain.model.Money;
import com.example.currency.domain.service.CurrencyConversionService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.PageTitle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;

@Route("") // 👈 Cambio principal: ruta raíz
@PageTitle("Currency Converter")
public class CurrencyConverterView extends VerticalLayout {
    private static final Logger logger = LoggerFactory.getLogger(CurrencyConverterView.class);
    private final CurrencyConversionService conversionService;

    private final BigDecimalField amountField = new BigDecimalField("Monto");
    private final ComboBox<Currency> fromCurrency = new ComboBox<>("De");
    private final ComboBox<Currency> toCurrency = new ComboBox<>("A");
    private final TextField resultField = new TextField("Resultado");
    private final Button convertButton = new Button("Convertir");

    public CurrencyConverterView(CurrencyConversionService conversionService) {
        this.conversionService = conversionService;
        configureComponents();
        buildLayout();
        loadCurrencies();
    }

    private void configureComponents() {
        logger.info("configureComponents");
        amountField.setPlaceholder("Ej: 100");
        amountField.getElement().setProperty("min", "0");
        amountField.getElement().setProperty("step", "0.01");
        amountField.setWidth("220px");

        fromCurrency.setItems(Currency.values());
        fromCurrency.setItemLabelGenerator(Currency::getDisplayName);
        fromCurrency.setRequired(true);
        fromCurrency.setWidth("220px");

        toCurrency.setItems(Currency.values());
        toCurrency.setItemLabelGenerator(Currency::getDisplayName);
        toCurrency.setRequired(true);
        toCurrency.setWidth("220px");

        resultField.setReadOnly(true);
        resultField.setPlaceholder("Resultado aparecerá aquí");

        convertButton.addClickListener(e -> convert());
        convertButton.addClassName("primary");
    }

    private void buildLayout() {
        logger.info("buildLayout");
        addClassName("converter-view");
        setSpacing(true);
        setPadding(true);
        setAlignItems(Alignment.CENTER);
        setMaxWidth("1800px"); // ✅ Más ancho para acomodar números grandes
        setWidthFull();

        HorizontalLayout inputLayout = new HorizontalLayout(amountField, fromCurrency, toCurrency);
        inputLayout.setDefaultVerticalComponentAlignment(Alignment.END);
        inputLayout.setWidthFull();

        add(
                new com.vaadin.flow.component.html.H1("💱 Conversor de Monedas"),
                inputLayout,
                convertButton,
                resultField
        );
    }

    private void loadCurrencies() {
        logger.info("loadCurrencies");
        fromCurrency.setValue(Currency.USD);
        toCurrency.setValue(Currency.ARS);
    }

    private void convert() {
        logger.info("convert");
        try {
            BigDecimal amount = amountField.getValue();
            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                Notification.show("Por favor ingrese un monto válido", 3000, Notification.Position.MIDDLE);
                return;
            }

            logger.info("fromCurrency.getValue() {} ", fromCurrency.getValue());
            logger.info("toCurrency.getValue() {} ", toCurrency.getValue());

            Currency from = fromCurrency.getValue();
            Currency to = toCurrency.getValue();

            if (from == null || to == null) {
                Notification.show("Seleccione ambas monedas", 3000, Notification.Position.MIDDLE);
                return;
            }

            Money source = new Money(amount, from);
            Money result = conversionService.convert(source, to);

            String formatted = String.format("%.2f %s", result.amount(), result.currency());
            resultField.setValue(formatted);

            resultField.setWidth("400px"); // o "100%" para usar todo el ancho
            resultField.setValue(formatted);

            Notification.show("✅ Conversión exitosa", 2000, Notification.Position.TOP_CENTER);

        } catch (Exception e) {
            logger.error("Error en conversión: ", e);
            Notification.show("Error: " + e.getMessage(), 5000, Notification.Position.MIDDLE);
        }
    }
}