package com.cheetmc.module.impl.movement;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import org.lwjgl.input.Keyboard;

public class SpiderModule extends Module {

    private static final double CLIMB_SPEED = 0.25D;

    public SpiderModule() {
        super("Spider", "Grimpe aux murs", Category.MOVEMENT, Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        if (mc().thePlayer.isCollidedHorizontally && !mc().thePlayer.onGround) {
            mc().thePlayer.motionY = CLIMB_SPEED;
        }
    }
}
