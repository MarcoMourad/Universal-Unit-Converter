package com.universalconverter.patterns.singleton;

import com.universalconverter.core.ConversionResult;
import com.universalconverter.core.UnitConverter;
import com.universalconverter.patterns.factory.ConverterFactory;
import com.universalconverter.patterns.observer.ConversionObserver;

import java.util.ArrayList;
import java.util.List;

public final class ConversionManager {
    private static final ConversionManager INSTANCE = new ConversionManager();
    private final List<ConversionObserver> observers = new ArrayList<>();
    private final ConverterFactory factory = new ConverterFactory();

    private ConversionManager() {}

    public static ConversionManager getInstance() {
        return INSTANCE;
    }

    public void addObserver(ConversionObserver observer) {
        observers.add(observer);
    }

    public List<String> unitsFor(String category) {
        return factory.create(category).units();
    }

    public void convert(String category, String rawValue, String from, String to) {
        ConversionResult result;
        if (rawValue == null || rawValue.isBlank()) {
            result = new ConversionResult(null, null);
        } else {
            try {
                double value = Double.parseDouble(rawValue.trim());
                if (!Double.isFinite(value)) throw new NumberFormatException();
                if (category.equals("Temperature") && from.equals("Kelvin") && value < 0) {
                    throw new IllegalArgumentException("Kelvin cannot be below zero");
                }
                UnitConverter converter = factory.create(category);
                double converted = converter.convert(value, from, to);
                String formatted = formatResult(converted);
                result = new ConversionResult(formatted, null);
            } catch (NumberFormatException exception) {
                result = new ConversionResult(null, "Enter a valid number");
            } catch (IllegalArgumentException exception) {
                result = new ConversionResult(null, exception.getMessage());
            }
        }
        for (ConversionObserver observer : List.copyOf(observers)) {
            observer.onConversionUpdated(result);
        }
    }

    private String formatResult(double value) {
        return java.math.BigDecimal.valueOf(value)
                .setScale(6, java.math.RoundingMode.HALF_UP)
                .stripTrailingZeros()
                .toPlainString();
    }
}
