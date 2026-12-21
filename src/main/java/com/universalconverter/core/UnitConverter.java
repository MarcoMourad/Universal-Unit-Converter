package com.universalconverter.core;

import java.util.List;

public interface UnitConverter {
    String category();
    List<String> units();
    double convert(double value, String from, String to);
}
