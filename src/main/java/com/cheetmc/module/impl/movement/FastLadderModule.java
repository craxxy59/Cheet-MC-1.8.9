package com.cheetmc.module.impl.movement;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import org.lwjgl.input.Keyboard;

public class FastLadderModule extends Module {

    public FastLadderModule() {
        super("FastLadder", "Grimpe plus vite aux échelles", Category.MOVEMENT, Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        if (mc().thePlayer.isOnLadder()) {
            if (mc().gameSettings.keyBindJump.isKeyDown()) {
                mc().thePlayer.motionY = 0.25D;
            } else if (mc().gameSettings.keyBindSneak.isKeyDown()) {
                mc().thePlayer.motionY = -0.25D;
            } else {
                mc().thePlayer.motionY = 0.15D;
            }
        }
    }
}
