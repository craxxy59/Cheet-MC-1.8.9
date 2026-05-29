package com.cheetmc.module.impl.movement;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import org.lwjgl.input.Keyboard;

public class SprintModule extends Module {

    public SprintModule() {
        super("Sprint", "Sprint automatique en avançant", Category.MOVEMENT, Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        if (mc().thePlayer.moveForward > 0 && !mc().thePlayer.isSneaking() && !mc().thePlayer.isCollidedHorizontally) {
            mc().thePlayer.setSprinting(true);
        }
    }
}
