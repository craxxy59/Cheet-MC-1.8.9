package com.cheetmc.module.impl.movement;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import com.cheetmc.setting.NumberSetting;
import org.lwjgl.input.Keyboard;

public class StepModule extends Module {

    private static final float DEFAULT_STEP = 0.6F;

    private final NumberSetting height = new NumberSetting("Hauteur", 1.0D, 0.6D, 2.5D, 0.1D);

    public StepModule() {
        super("Step", "Monte les blocs plus haut", Category.MOVEMENT, Keyboard.KEY_NONE);
        addSetting(height);
    }

    @Override
    protected void onDisable() {
        if (mc().thePlayer != null) {
            mc().thePlayer.stepHeight = DEFAULT_STEP;
        }
    }

    @Override
    public void onTick() {
        mc().thePlayer.stepHeight = height.getValue().floatValue();
    }
}
