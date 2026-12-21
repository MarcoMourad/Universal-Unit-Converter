package com.universalconverter.patterns.factory;

import com.universalconverter.core.CategoryConverters;
import com.universalconverter.core.UnitConverter;
import com.universalconverter.patterns.adapter.ConverterAdapter;
import com.universalconverter.patterns.proxy.ConverterProxy;

public final class ConverterFactory {
    public UnitConverter create(String category) {
        return new ConverterProxy(new ConverterAdapter(CategoryConverters.create(category)));
    }
}
