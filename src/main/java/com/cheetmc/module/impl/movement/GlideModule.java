package com.cheetmc.module.impl.movement;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import org.lwjgl.input.Keyboard;

public class GlideModule extends Module {

    public GlideModule() {
        super("Glide", "Chute lente (plane)", Category.MOVEMENT, Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        if (!mc().thePlayer.onGround && mc().thePlayer.motionY < 0) {
            mc().thePlayer.motionY = -0.12D;
        }
    }
}
