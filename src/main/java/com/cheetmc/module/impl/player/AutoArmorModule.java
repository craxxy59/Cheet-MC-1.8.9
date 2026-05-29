package com.cheetmc.module.impl.player;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import com.cheetmc.util.Timer;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Keyboard;

public class AutoArmorModule extends Module {

    private static final long DELAY_MS = 200L;
    private final Timer equipTimer = new Timer();

    public AutoArmorModule() {
        super("AutoArmor", "Équipe automatiquement la meilleure armure", Category.PLAYER, Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        if (!equipTimer.hasElapsed(DELAY_MS) || mc().currentScreen != null) {
            return;
        }

        for (int armorSlot = 0; armorSlot < 4; armorSlot++) {
            int bestInvSlot = findBestArmor(armorSlot);
            if (bestInvSlot < 0) {
                continue;
            }
            ItemStack current = mc().thePlayer.inventory.armorInventory[armorSlot];
            ItemStack candidate = mc().thePlayer.inventory.mainInventory[bestInvSlot];

            if (current == null || getArmorValue(candidate, armorSlot) > getArmorValue(current, armorSlot)) {
                shiftClick(bestInvSlot);
                equipTimer.reset();
                return;
            }
        }
    }

    private int findBestArmor(int armorType) {
        int best = -1;
        int bestValue = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc().thePlayer.inventory.mainInventory[i];
            if (stack == null || !(stack.getItem() instanceof ItemArmor)) {
                continue;
            }
            ItemArmor armor = (ItemArmor) stack.getItem();
            if (armor.armorType != armorType) {
                continue;
            }
            int value = getArmorValue(stack, armorType);
            if (value > bestValue) {
                bestValue = value;
                best = i;
            }
        }
        return best;
    }

    private int getArmorValue(ItemStack stack, int armorType) {
        if (stack == null || !(stack.getItem() instanceof ItemArmor)) {
            return 0;
        }
        ItemArmor armor = (ItemArmor) stack.getItem();
        if (armor.armorType != armorType) {
            return 0;
        }
        int prot = EnchantmentHelper.getEnchantmentLevel(Enchantment.protection.effectId, stack);
        return armor.damageReduceAmount + prot * 2;
    }

    private void shiftClick(int invIndex) {
        int windowSlot = invIndex < 9 ? invIndex + 36 : invIndex;
        mc().playerController.windowClick(
                mc().thePlayer.inventoryContainer.windowId,
                windowSlot,
                0,
                1,
                mc().thePlayer
        );
    }
}
