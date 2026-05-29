package com.cheetmc.module.impl.misc;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import org.lwjgl.input.Keyboard;

public class FastFallModule extends Module {

    public FastFallModule() {
        super("FastFall", "Tombe plus vite", Category.MISC, Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        if (!mc().thePlayer.onGround && mc().thePlayer.motionY < 0) {
            mc().thePlayer.motionY -= 0.15D;
        }
    }
}
