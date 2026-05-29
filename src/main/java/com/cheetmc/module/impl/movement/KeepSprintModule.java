package com.cheetmc.module.impl.movement;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import org.lwjgl.input.Keyboard;

public class KeepSprintModule extends Module {

    public KeepSprintModule() {
        super("KeepSprint", "Garde le sprint après un hit", Category.MOVEMENT, Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        if (mc().thePlayer.hurtTime > 0 && mc().thePlayer.moveForward > 0) {
            mc().thePlayer.setSprinting(true);
        }
    }
}
