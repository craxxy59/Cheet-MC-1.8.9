package com.cheetmc.module.impl.movement;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

public class InvWalkModule extends Module {

    public InvWalkModule() {
        super("InvWalk", "Marche avec l'inventaire ouvert", Category.MOVEMENT, Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        if (mc().currentScreen == null) {
            return;
        }
        KeyBinding.setKeyBindState(mc().gameSettings.keyBindForward.getKeyCode(),
                Keyboard.isKeyDown(mc().gameSettings.keyBindForward.getKeyCode()));
        KeyBinding.setKeyBindState(mc().gameSettings.keyBindBack.getKeyCode(),
                Keyboard.isKeyDown(mc().gameSettings.keyBindBack.getKeyCode()));
        KeyBinding.setKeyBindState(mc().gameSettings.keyBindLeft.getKeyCode(),
                Keyboard.isKeyDown(mc().gameSettings.keyBindLeft.getKeyCode()));
        KeyBinding.setKeyBindState(mc().gameSettings.keyBindRight.getKeyCode(),
                Keyboard.isKeyDown(mc().gameSettings.keyBindRight.getKeyCode()));
        KeyBinding.setKeyBindState(mc().gameSettings.keyBindJump.getKeyCode(),
                Keyboard.isKeyDown(mc().gameSettings.keyBindJump.getKeyCode()));
        KeyBinding.setKeyBindState(mc().gameSettings.keyBindSprint.getKeyCode(),
                Keyboard.isKeyDown(mc().gameSettings.keyBindSprint.getKeyCode()));
    }
}
