package com.cheetmc.module.impl.player;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import org.lwjgl.input.Keyboard;

public class AutoToolModule extends Module {

    public AutoToolModule() {
        super("AutoTool", "Sélectionne le meilleur outil en cassant", Category.PLAYER, Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        if (!mc().gameSettings.keyBindAttack.isKeyDown() || mc().objectMouseOver == null) {
            return;
        }
        net.minecraft.util.MovingObjectPosition mop = mc().objectMouseOver;
        if (mop.typeOfHit != net.minecraft.util.MovingObjectPosition.MovingObjectType.BLOCK) {
            return;
        }

        BlockPos pos = mop.getBlockPos();
        IBlockState state = mc().theWorld.getBlockState(pos);
        Block block = state.getBlock();
        int bestSlot = -1;
        float bestSpeed = 1.0F;

        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc().thePlayer.inventory.mainInventory[i];
            if (stack == null) {
                continue;
            }
            float speed = stack.getStrVsBlock(block);
            if (speed > bestSpeed) {
                bestSpeed = speed;
                bestSlot = i;
            }
        }

        if (bestSlot >= 0 && bestSlot != mc().thePlayer.inventory.currentItem) {
            mc().thePlayer.inventory.currentItem = bestSlot;
        }
    }
}
