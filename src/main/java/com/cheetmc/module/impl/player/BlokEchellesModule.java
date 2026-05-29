package com.cheetmc.module.impl.player;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import com.cheetmc.setting.BooleanSetting;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Keyboard;

public class BlokEchellesModule extends Module {

    private final BooleanSetting onlyFullBlocks = new BooleanSetting("Blocs pleins seulement", true);

    private int prevStackSize = -1;
    private int prevSlot = -1;

    public BlokEchellesModule() {
        super("Blok Echelles", "Passe au slot echelle apres avoir pose un bloc", Category.PLAYER, Keyboard.KEY_NONE);
        addSetting(onlyFullBlocks);
    }

    @Override
    protected void onEnable() {
        resetTrack();
    }

    @Override
    protected void onDisable() {
        resetTrack();
    }

    @Override
    public void onTick() {
        if (mc().thePlayer == null || mc().currentScreen != null) {
            resetTrack();
            return;
        }

        int slot = mc().thePlayer.inventory.currentItem;
        ItemStack held = mc().thePlayer.getHeldItem();

        if (held == null || !(held.getItem() instanceof ItemBlock) || !isBridgeBlock((ItemBlock) held.getItem())) {
            resetTrack();
            return;
        }

        int size = held.stackSize;
        if (prevSlot == slot && prevStackSize > 0 && size < prevStackSize) {
            switchToLadderSlot();
        }

        prevSlot = slot;
        prevStackSize = size;
    }

    private boolean isBridgeBlock(ItemBlock itemBlock) {
        Block block = itemBlock.getBlock();
        if (block == null || block == Blocks.ladder) {
            return false;
        }
        if (!onlyFullBlocks.getValue()) {
            return true;
        }
        return block.isFullCube();
    }

    private void switchToLadderSlot() {
        int ladderSlot = findLadderSlot();
        if (ladderSlot >= 0) {
            mc().thePlayer.inventory.currentItem = ladderSlot;
            prevSlot = ladderSlot;
            ItemStack ladder = mc().thePlayer.getHeldItem();
            prevStackSize = ladder != null ? ladder.stackSize : -1;
        }
    }

    private int findLadderSlot() {
        Item ladderItem = Item.getItemFromBlock(Blocks.ladder);
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc().thePlayer.inventory.mainInventory[i];
            if (stack != null && stack.getItem() == ladderItem) {
                return i;
            }
        }
        return -1;
    }

    private void resetTrack() {
        prevStackSize = -1;
        prevSlot = -1;
    }
}
