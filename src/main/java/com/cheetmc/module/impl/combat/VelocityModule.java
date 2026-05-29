package com.cheetmc.module.impl.combat;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import com.cheetmc.setting.NumberSetting;
import org.lwjgl.input.Keyboard;

public class VelocityModule extends Module {

    private final NumberSetting horizontal = new NumberSetting("Horizontal %", 65.0D, 0.0D, 100.0D, 5.0D);

    public VelocityModule() {
        super("Velocity", "Réduit le knockback reçu", Category.COMBAT, Keyboard.KEY_NONE);
        addSetting(horizontal);
    }

    @Override
    public void onTick() {
        if (mc().thePlayer.hurtTime <= 0 || mc().thePlayer.hurtTime < mc().thePlayer.maxHurtTime - 2) {
            return;
        }
        double factor = horizontal.getValue() / 100.0D;
        mc().thePlayer.motionX *= factor;
        mc().thePlayer.motionZ *= factor;
    }
}
