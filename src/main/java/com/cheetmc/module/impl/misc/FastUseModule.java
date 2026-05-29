package com.cheetmc.module.impl.misc;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import org.lwjgl.input.Keyboard;

public class FastUseModule extends Module {

    public FastUseModule() {
        super("FastUse", "Utilise les items plus vite (right click)", Category.MISC, Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        try {
            net.minecraftforge.fml.relauncher.ReflectionHelper.setPrivateValue(
                    net.minecraft.client.Minecraft.class, mc(),
                    0, "rightClickDelayTimer", "field_71467_ac"
            );
        } catch (Exception ignored) {
        }
    }
}
