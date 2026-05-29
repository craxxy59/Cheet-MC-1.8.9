package com.cheetmc.module.impl.combat;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import com.cheetmc.util.Timer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import org.lwjgl.input.Keyboard;
import java.util.List;

public class AutoPotModule extends Module {

    private static final float HEALTH_THRESHOLD = 10.0F;
    private static final long THROW_DELAY_MS = 800L;

    private final Timer throwTimer = new Timer();

    public AutoPotModule() {
        super("AutoPot", "Lance une potion de soin si vie basse", Category.COMBAT, Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        if (mc().thePlayer.getHealth() > HEALTH_THRESHOLD || mc().currentScreen != null) {
            return;
        }
        if (!throwTimer.hasElapsed(THROW_DELAY_MS)) {
            return;
        }
        int slot = findHealPotSlot();
        if (slot < 0) {
            return;
        }
        int prev = mc().thePlayer.inventory.currentItem;
        mc().thePlayer.inventory.currentItem = slot;
        mc().playerController.sendUseItem(mc().thePlayer, mc().theWorld, mc().thePlayer.inventory.getCurrentItem());
        mc().thePlayer.inventory.currentItem = prev;
        throwTimer.reset();
    }

    private int findHealPotSlot() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc().thePlayer.inventory.mainInventory[i];
            if (stack != null && stack.getItem() == Items.potionitem) {
                List<PotionEffect> effects = Items.potionitem.getEffects(stack);
                PotionEffect effect = (effects == null || effects.isEmpty()) ? null : effects.get(0);
                if (effect != null && effect.getPotionID() == Potion.heal.id) {
                    return i;
                }
            }
        }
        return -1;
    }
}
