package com.cheetmc.util;

import org.lwjgl.input.Keyboard;

public final class KeybindUtil {

    private KeybindUtil() {
    }

    public static String getDisplayName(int key) {
        if (key == 0 || key == Keyboard.KEY_NONE) {
            return "Aucune";
        }
        String name = Keyboard.getKeyName(key);
        if (name == null || name.isEmpty()) {
            return "KEY_" + key;
        }
        return name.toUpperCase();
    }
}
