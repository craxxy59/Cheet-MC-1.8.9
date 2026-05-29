package com.cheetmc.module.impl.render;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import net.minecraft.potion.Potion;
import org.lwjgl.input.Keyboard;

public class AntiBlindModule extends Module {

    public AntiBlindModule() {
        super("AntiBlind", "Supprime cécité / noirceur", Category.RENDER, Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        mc().thePlayer.removePotionEffect(Potion.blindness.id);
        mc().thePlayer.removePotionEffect(Potion.confusion.id);
    }
}
