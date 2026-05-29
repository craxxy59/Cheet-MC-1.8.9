package com.cheetmc.module.impl.player;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import org.lwjgl.input.Keyboard;

public class AntiFireModule extends Module {

    public AntiFireModule() {
        super("AntiFire", "Éteint le feu instantanément", Category.PLAYER, Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        if (mc().thePlayer.isBurning()) {
            mc().thePlayer.extinguish();
        }
    }
}
