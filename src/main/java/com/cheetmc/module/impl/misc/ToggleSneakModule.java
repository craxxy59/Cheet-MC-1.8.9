package com.cheetmc.module.impl.misc;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

public class ToggleSneakModule extends Module {

    private boolean sneaking;

    public ToggleSneakModule() {
        super("ToggleSneak", "Sneak en toggle (touche sneak)", Category.MISC, Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        if (mc().gameSettings.keyBindSneak.isPressed()) {
            sneaking = !sneaking;
        }
        KeyBinding.setKeyBindState(mc().gameSettings.keyBindSneak.getKeyCode(), sneaking);
    }

    @Override
    protected void onDisable() {
        sneaking = false;
        KeyBinding.setKeyBindState(mc().gameSettings.keyBindSneak.getKeyCode(), false);
    }
}
