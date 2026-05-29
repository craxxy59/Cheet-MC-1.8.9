package com.cheetmc.module.impl.render;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import org.lwjgl.input.Keyboard;

public class NoWeatherModule extends Module {

    public NoWeatherModule() {
        super("NoWeather", "Supprime pluie / neige (client)", Category.RENDER, Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        mc().theWorld.getWorldInfo().setRaining(false);
        mc().theWorld.getWorldInfo().setRainTime(0);
        mc().theWorld.getWorldInfo().setThundering(false);
        mc().theWorld.getWorldInfo().setThunderTime(0);
    }
}
