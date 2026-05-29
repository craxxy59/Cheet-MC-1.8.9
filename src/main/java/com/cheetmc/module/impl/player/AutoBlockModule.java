package com.cheetmc.module.impl.player;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import com.cheetmc.setting.NumberSetting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class AutoBlockModule extends Module {

    private final NumberSetting chance = new NumberSetting("Chance %", 100.0D, 0.0D, 100.0D, 5.0D);

    public AutoBlockModule() {
        super("AutoBlock", "Bloque avec l'épée en main", Category.PLAYER, Keyboard.KEY_NONE);
        addSetting(chance);
    }

    @Override
    public void onTick() {
        if (!Mouse.isButtonDown(0) || mc().thePlayer.isUsingItem()) {
            return;
        }
        ItemStack held = mc().thePlayer.getHeldItem();
        if (held == null || !(held.getItem() instanceof ItemSword)) {
            return;
        }
        if (Math.random() * 100.0D > chance.getValue()) {
            return;
        }
        mc().playerController.sendUseItem(mc().thePlayer, mc().theWorld, held);
    }
}
