package com.cheetmc.setting;

public class NumberSetting extends Setting<Double> {

    private final double min;
    private final double max;
    private final double increment;

    public NumberSetting(String name, double defaultValue, double min, double max, double increment) {
        super(name, clamp(defaultValue, min, max));
        this.min = min;
        this.max = max;
        this.increment = increment;
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    public double getIncrement() {
        return increment;
    }

    public void increment(boolean up) {
        double next = getValue() + (up ? increment : -increment);
        setValue(clamp(next, min, max));
    }

    @Override
    public String getDisplayValue() {
        if (increment >= 1.0D) {
            return String.valueOf((int) Math.round(getValue()));
        }
        return String.format("%.1f", getValue());
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
