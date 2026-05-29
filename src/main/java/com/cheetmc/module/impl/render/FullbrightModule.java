package com.cheetmc.module.impl.render;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import org.lwjgl.input.Keyboard;

public class FullbrightModule extends Module {

    private float previousGamma;

    public FullbrightModule() {
        super("Fullbright", "Luminosité maximale (gamma)", Category.RENDER, Keyboard.KEY_NONE);
    }

    @Override
    protected void onEnable() {
        previousGamma = mc().gameSettings.gammaSetting;
        mc().gameSettings.gammaSetting = 100.0F;
    }

    @Override
    protected void onDisable() {
        mc().gameSettings.gammaSetting = previousGamma;
    }
}
