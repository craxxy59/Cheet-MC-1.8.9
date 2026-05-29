package com.cheetmc.module.impl.movement;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import org.lwjgl.input.Keyboard;

public class HighJumpModule extends Module {

    public HighJumpModule() {
        super("HighJump", "Saut plus haut", Category.MOVEMENT, Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        if (mc().thePlayer.onGround && mc().gameSettings.keyBindJump.isKeyDown()) {
            mc().thePlayer.motionY = 0.62D;
        }
    }
}
