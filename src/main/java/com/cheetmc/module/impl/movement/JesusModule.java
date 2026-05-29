package com.cheetmc.module.impl.movement;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import org.lwjgl.input.Keyboard;

public class JesusModule extends Module {

    public JesusModule() {
        super("Jesus", "Marche sur l'eau / la lave", Category.MOVEMENT, Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        if (mc().thePlayer.isInWater() || mc().thePlayer.isInLava()) {
            mc().thePlayer.motionY = 0.1D;
            if (mc().thePlayer.moveForward != 0 || mc().thePlayer.moveStrafing != 0) {
                mc().thePlayer.motionY = 0.0D;
            }
        }
    }
}
