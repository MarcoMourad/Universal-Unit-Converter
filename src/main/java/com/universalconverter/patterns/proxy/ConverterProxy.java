package com.universalconverter.patterns.proxy;

import com.universalconverter.core.UnitConverter;

import java.util.List;

public final class ConverterProxy implements UnitConverter {
    private final UnitConverter converter;

    public ConverterProxy(UnitConverter converter) {
        this.converter = converter;
    }

    @Override
    public String category() {
        return converter.category();
    }

    @Override
    public List<String> units() {
        return converter.units();
    }

    @Override
    public double convert(double value, String from, String to) {
        if (!units().contains(from) || !units().contains(to)) {
            throw new IllegalArgumentException("Unknown unit");
        }
        return converter.convert(value, from, to);
    }
}
