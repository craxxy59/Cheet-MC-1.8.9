package com.cheetmc.module.impl.render;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import org.lwjgl.input.Keyboard;

public class NoHurtCamModule extends Module {

    public NoHurtCamModule() {
        super("NoHurtCam", "Supprime le tremblement quand tu prends des dégâts", Category.RENDER, Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        mc().thePlayer.hurtTime = 0;
        mc().thePlayer.maxHurtTime = 0;
    }
}
