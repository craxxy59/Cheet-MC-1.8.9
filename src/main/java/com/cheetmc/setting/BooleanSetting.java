package com.cheetmc.setting;

public class BooleanSetting extends Setting<Boolean> {

    public BooleanSetting(String name, boolean defaultValue) {
        super(name, defaultValue);
    }

    public void toggle() {
        setValue(!getValue());
    }

    @Override
    public String getDisplayValue() {
        return getValue() ? "ON" : "OFF";
    }
}
