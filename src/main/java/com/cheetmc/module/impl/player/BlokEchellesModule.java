package com.cheetmc.module.impl.player;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import com.cheetmc.setting.BooleanSetting;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class BlokEchellesModule extends Module {

    private final BooleanSetting onlyFullBlocks = new BooleanSetting("Blocs pleins seulement", true);

    private boolean registered;
    private boolean wasRightMouseDown;
    private boolean clickStartedWithBlock;
    private int switchCooldown;
    private int prevStackSize = -1;
    private int prevSlot = -1;

    public BlokEchellesModule() {
        super("Blok Echelles", "Passe au slot echelle apres avoir pose un bloc", Category.PLAYER, Keyboard.KEY_NONE);
        addSetting(onlyFullBlocks);
    }

    @Override
    protected void onEnable() {
        registerBus();
        resetTrack();
    }

    @Override
    protected void onDisable() {
        unregisterBus();
        resetTrack();
    }

    @Override
    public void onTick() {
        if (!isEnabled() || mc().thePlayer == null || mc().currentScreen != null) {
            resetMouseTrack();
            return;
        }

        if (switchCooldown > 0) {
            switchCooldown--;
            if (switchCooldown == 0) {
                switchToLadderSlot();
            }
        }

        trackStackPlace();
        trackRightClickRelease();
    }

    @SubscribeEvent
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (!isEnabled() || mc().thePlayer == null || event.entityPlayer != mc().thePlayer) {
            return;
        }
        if (!event.world.isRemote) {
            return;
        }
        if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK
                && event.action != PlayerInteractEvent.Action.RIGHT_CLICK_AIR) {
            return;
        }
        if (!isValidBlockStack(event.entityPlayer.getHeldItem())) {
            return;
        }
        if (event.action == PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK
                && mc().objectMouseOver != null
                && mc().objectMouseOver.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) {
            return;
        }
        scheduleLadderSwitch();
    }

    private void trackRightClickRelease() {
        boolean rightDown = Mouse.isButtonDown(1);

        if (rightDown && isValidBlockStack(mc().thePlayer.getHeldItem())) {
            clickStartedWithBlock = true;
        }

        if (wasRightMouseDown && !rightDown && clickStartedWithBlock) {
            scheduleLadderSwitch();
            clickStartedWithBlock = false;
        }

        wasRightMouseDown = rightDown;
    }

    private void trackStackPlace() {
        int slot = mc().thePlayer.inventory.currentItem;
        ItemStack held = mc().thePlayer.getHeldItem();

        if (!isValidBlockStack(held)) {
            prevStackSize = -1;
            prevSlot = -1;
            return;
        }

        int size = held.stackSize;
        if (prevSlot == slot && prevStackSize > 0 && size < prevStackSize) {
            scheduleLadderSwitch();
        }

        prevSlot = slot;
        prevStackSize = size;
    }

    private void scheduleLadderSwitch() {
        if (switchCooldown > 0) {
            return;
        }
        switchCooldown = 1;
    }

    private void switchToLadderSlot() {
        int ladderSlot = findLadderSlot();
        if (ladderSlot < 0) {
            return;
        }
        mc().thePlayer.inventory.currentItem = ladderSlot;
        prevSlot = ladderSlot;
        ItemStack ladder = mc().thePlayer.getHeldItem();
        prevStackSize = ladder != null ? ladder.stackSize : -1;
    }

    private boolean isValidBlockStack(ItemStack stack) {
        if (stack == null || !(stack.getItem() instanceof ItemBlock)) {
            return false;
        }
        Block block = ((ItemBlock) stack.getItem()).getBlock();
        if (block == null || block == Blocks.ladder) {
            return false;
        }
        if (!onlyFullBlocks.getValue()) {
            return true;
        }
        return block.isFullCube() || block.isBlockNormalCube();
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

    private void registerBus() {
        if (!registered) {
            MinecraftForge.EVENT_BUS.register(this);
            registered = true;
        }
    }

    private void unregisterBus() {
        if (registered) {
            MinecraftForge.EVENT_BUS.unregister(this);
            registered = false;
        }
    }

    private void resetTrack() {
        prevStackSize = -1;
        prevSlot = -1;
        switchCooldown = 0;
        resetMouseTrack();
    }

    private void resetMouseTrack() {
        wasRightMouseDown = false;
        clickStartedWithBlock = false;
    }
}
