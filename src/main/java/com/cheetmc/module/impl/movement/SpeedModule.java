package com.cheetmc.module.impl.movement;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import com.cheetmc.setting.NumberSetting;
import org.lwjgl.input.Keyboard;

public class SpeedModule extends Module {

    private final NumberSetting multiplier = new NumberSetting("Multiplicateur", 1.35D, 1.0D, 2.5D, 0.05D);

    public SpeedModule() {
        super("Speed", "Multiplie la vitesse au sol", Category.MOVEMENT, Keyboard.KEY_NONE);
        addSetting(multiplier);
    }

    @Override
    public void onTick() {
        if (mc().thePlayer.onGround && (mc().thePlayer.moveForward != 0 || mc().thePlayer.moveStrafing != 0)) {
            double mult = multiplier.getValue();
            mc().thePlayer.motionX *= mult;
            mc().thePlayer.motionZ *= mult;
        }
    }
}
