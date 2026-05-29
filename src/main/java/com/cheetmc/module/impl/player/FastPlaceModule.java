package com.cheetmc.module.impl.player;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.input.Keyboard;

public class FastPlaceModule extends Module {

    public FastPlaceModule() {
        super("FastPlace", "Supprime le délai de pose de blocs", Category.PLAYER, Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        try {
            ReflectionHelper.findField(Minecraft.class, "rightClickDelayTimer", "field_71467_ac")
                    .setInt(mc(), 0);
        } catch (Exception ignored) {
            // champ inaccessible
        }
    }
}
