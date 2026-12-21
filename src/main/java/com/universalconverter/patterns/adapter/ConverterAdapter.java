package com.universalconverter.patterns.adapter;

import com.universalconverter.core.UnitConverter;

import java.util.List;

public final class ConverterAdapter implements UnitConverter {
    private final UnitConverter converter;

    public ConverterAdapter(UnitConverter converter) {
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
        return converter.convert(value, from, to);
    }
}
