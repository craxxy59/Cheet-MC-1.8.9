package com.cheetmc.module.impl.player;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import com.cheetmc.util.Timer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Keyboard;

public class AutoGapModule extends Module {

    private static final float HEALTH_THRESHOLD = 14.0F;
    private static final long EAT_DELAY_MS = 1200L;

    private final Timer eatTimer = new Timer();

    public AutoGapModule() {
        super("AutoGap", "Mange une golden apple si vie basse", Category.PLAYER, Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        if (mc().thePlayer.getHealth() > HEALTH_THRESHOLD || mc().thePlayer.isUsingItem()) {
            return;
        }
        if (!eatTimer.hasElapsed(EAT_DELAY_MS)) {
            return;
        }
        int slot = findGapSlot();
        if (slot < 0) {
            return;
        }
        int prev = mc().thePlayer.inventory.currentItem;
        mc().thePlayer.inventory.currentItem = slot;
        mc().playerController.sendUseItem(mc().thePlayer, mc().theWorld, mc().thePlayer.inventory.getCurrentItem());
        mc().thePlayer.inventory.currentItem = prev;
        eatTimer.reset();
    }

    private int findGapSlot() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc().thePlayer.inventory.mainInventory[i];
            if (stack != null && stack.getItem() == Items.golden_apple) {
                return i;
            }
        }
        return -1;
    }
}
