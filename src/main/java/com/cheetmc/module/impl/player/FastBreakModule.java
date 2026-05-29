package com.cheetmc.module.impl.player;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.input.Keyboard;

public class FastBreakModule extends Module {

    public FastBreakModule() {
        super("FastBreak", "Casse les blocs plus vite", Category.PLAYER, Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        try {
            ReflectionHelper.setPrivateValue(
                    PlayerControllerMP.class, mc().playerController, 0,
                    "blockHitDelay", "field_78781_i"
            );
            ReflectionHelper.setPrivateValue(
                    PlayerControllerMP.class, mc().playerController, 1.0F,
                    "curBlockDamageMP", "field_78770_f"
            );
        } catch (Exception ignored) {
        }
    }
}
