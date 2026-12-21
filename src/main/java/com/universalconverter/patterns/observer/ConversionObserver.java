package com.universalconverter.patterns.observer;

import com.universalconverter.core.ConversionResult;

public interface ConversionObserver {
    void onConversionUpdated(ConversionResult result);
}
