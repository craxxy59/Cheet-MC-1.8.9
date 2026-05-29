package com.cheetmc.module.impl.misc;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import org.lwjgl.input.Keyboard;

public class AutoRespawnModule extends Module {

    public AutoRespawnModule() {
        super("AutoRespawn", "Respawn automatique à la mort", Category.MISC, Keyboard.KEY_NONE);
        setEnabled(true);
    }

    @Override
    public void onTick() {
        if (mc().thePlayer.isDead) {
            mc().thePlayer.respawnPlayer();
        }
    }
}
