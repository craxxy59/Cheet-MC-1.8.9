package com.cheetmc.setting;

public class ModeSetting extends Setting<String> {

    private final String[] modes;

    public ModeSetting(String name, String defaultMode, String... modes) {
        super(name, defaultMode);
        this.modes = modes;
    }

    public String[] getModes() {
        return modes;
    }

    public void cycle() {
        int index = 0;
        for (int i = 0; i < modes.length; i++) {
            if (modes[i].equalsIgnoreCase(getValue())) {
                index = i;
                break;
            }
        }
        setValue(modes[(index + 1) % modes.length]);
    }

    @Override
    public String getDisplayValue() {
        return getValue();
    }
}
