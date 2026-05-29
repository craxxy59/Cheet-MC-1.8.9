package com.cheetmc.module.impl.player;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import org.lwjgl.input.Keyboard;

public class NoSlowModule extends Module {

    public NoSlowModule() {
        super("NoSlow", "Mange / bloque sans ralentir", Category.PLAYER, Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        if (mc().thePlayer.isUsingItem() && !mc().thePlayer.isRiding()) {
            mc().thePlayer.movementInput.moveForward *= 5.0F;
            mc().thePlayer.movementInput.moveStrafe *= 5.0F;
        }
    }
}
