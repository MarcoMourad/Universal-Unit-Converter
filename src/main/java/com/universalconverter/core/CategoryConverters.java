package com.universalconverter.core;

import java.util.List;
import java.util.Map;

public final class CategoryConverters {
    private CategoryConverters() {}

    public static UnitConverter create(String category) {
        return switch (category) {
            case "Length" -> new LinearConverter(category, List.of("Meter", "Kilometer", "Centimeter", "Millimeter", "Mile", "Foot"), Map.of("Meter", 1d, "Kilometer", 1000d, "Centimeter", 0.01d, "Millimeter", 0.001d, "Mile", 1609.344d, "Foot", 0.3048d));
            case "Weight" -> new LinearConverter(category, List.of("Gram", "Kilogram", "Milligram", "Pound", "Ounce"), Map.of("Gram", 1d, "Kilogram", 1000d, "Milligram", 0.001d, "Pound", 453.59237d, "Ounce", 28.349523125d));
            case "Time" -> new LinearConverter(category, List.of("Second", "Minute", "Hour", "Day"), Map.of("Second", 1d, "Minute", 60d, "Hour", 3600d, "Day", 86400d));
            case "Data Storage" -> new LinearConverter(category, List.of("Byte", "Kilobyte", "Megabyte", "Gigabyte", "Terabyte"), Map.of("Byte", 1d, "Kilobyte", 1000d, "Megabyte", 1_000_000d, "Gigabyte", 1_000_000_000d, "Terabyte", 1_000_000_000_000d));
            case "Temperature" -> new TemperatureConverter();
            default -> throw new IllegalArgumentException("Unknown category: " + category);
        };
    }

    private record LinearConverter(String category, List<String> units, Map<String, Double> factors) implements UnitConverter {
        @Override public double convert(double value, String from, String to) {
            return value * factors.get(from) / factors.get(to);
        }
    }

    private static final class TemperatureConverter implements UnitConverter {
        private final List<String> units = List.of("Celsius", "Fahrenheit", "Kelvin");
        @Override public String category() { return "Temperature"; }
        @Override public List<String> units() { return units; }
        @Override public double convert(double value, String from, String to) {
            double celsius = switch (from) {
                case "Celsius" -> value;
                case "Fahrenheit" -> (value - 32) * 5 / 9;
                case "Kelvin" -> value - 273.15;
                default -> throw new IllegalArgumentException("Unknown unit");
            };
            return switch (to) {
                case "Celsius" -> celsius;
                case "Fahrenheit" -> celsius * 9 / 5 + 32;
                case "Kelvin" -> celsius + 273.15;
                default -> throw new IllegalArgumentException("Unknown unit");
            };
        }
    }
}
