package com.cheetmc.module.impl.player;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.input.Keyboard;

public class FastEatModule extends Module {

    public FastEatModule() {
        super("FastEat", "Mange / boit plus vite", Category.PLAYER, Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        if (!mc().thePlayer.isUsingItem()) {
            return;
        }
        try {
            ReflectionHelper.setPrivateValue(
                    EntityPlayer.class, mc().thePlayer, 1,
                    "itemInUseCount", "field_71072_bT"
            );
        } catch (Exception ignored) {
        }
    }
}
