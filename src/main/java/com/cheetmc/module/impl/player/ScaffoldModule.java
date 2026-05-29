package com.cheetmc.module.impl.player;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import com.cheetmc.setting.BooleanSetting;
import com.cheetmc.setting.NumberSetting;
import com.cheetmc.util.Timer;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.input.Keyboard;

public class ScaffoldModule extends Module {

    private final NumberSetting delay = new NumberSetting("Delai ms", 0.0D, 0.0D, 150.0D, 10.0D);
    private final BooleanSetting rotate = new BooleanSetting("Rotation", true);
    private final BooleanSetting rotateSilent = new BooleanSetting("Rotation silencieuse", true);
    private final BooleanSetting tower = new BooleanSetting("Tower", false);
    private final BooleanSetting keepSlot = new BooleanSetting("Garder slot", true);
    private final BooleanSetting sneakDescend = new BooleanSetting("Sneak descente", true);
    private final BooleanSetting sneakEdgeOnly = new BooleanSetting("Sneak au bord", false);

    private final Timer placeTimer = new Timer();
    private float serverYaw;
    private float serverPitch;
    private boolean sneakPacketActive;

    public ScaffoldModule() {
        super("Scaffold", "Pose des blocs sous tes pieds / devant", Category.PLAYER, Keyboard.KEY_NONE);
        addSetting(delay);
        addSetting(rotate);
        addSetting(rotateSilent);
        addSetting(tower);
        addSetting(keepSlot);
        addSetting(sneakDescend);
        addSetting(sneakEdgeOnly);
    }

    @Override
    protected void onEnable() {
        if (mc().thePlayer != null) {
            serverYaw = mc().thePlayer.rotationYaw;
            serverPitch = mc().thePlayer.rotationPitch;
        }
    }

    @Override
    protected void onDisable() {
        setSneakActive(false);
    }

    @Override
    public void onTick() {
        if (mc().currentScreen != null || mc().thePlayer == null || mc().theWorld == null) {
            return;
        }

        resetRightClickDelay();

        boolean towerMode = tower.getValue() && mc().gameSettings.keyBindJump.isKeyDown();
        setSneakActive(shouldSneak(towerMode));

        if (towerMode) {
            tryPlace(getUnderFeet());
            restoreView();
            return;
        }

        BlockPos target = getUnderFeet();
        if (!mc().theWorld.isAirBlock(target)) {
            target = getAheadTarget();
        }

        if (target != null) {
            tryPlace(target);
        }

        restoreView();
    }

    private boolean shouldSneak(boolean towerMode) {
        if (towerMode) {
            return false;
        }
        if (sneakEdgeOnly.getValue()) {
            return isAtEdge();
        }
        return sneakDescend.getValue();
    }

    /** Bord de bloc : vide devant aux pieds (même logique qu'Eagle). */
    private boolean isAtEdge() {
        if (mc().theWorld.isAirBlock(getUnderFeet())) {
            return true;
        }

        double mx;
        double mz;
        float yawRad = (float) Math.toRadians(mc().thePlayer.rotationYaw);
        float forward = mc().thePlayer.moveForward;
        float strafe = mc().thePlayer.moveStrafing;

        if (forward != 0.0F || strafe != 0.0F) {
            mx = -MathHelper.sin(yawRad) * forward + MathHelper.cos(yawRad) * strafe;
            mz = MathHelper.cos(yawRad) * forward + MathHelper.sin(yawRad) * strafe;
            double len = Math.sqrt(mx * mx + mz * mz);
            if (len < 0.01D) {
                return false;
            }
            mx /= len;
            mz /= len;
        } else {
            mx = -MathHelper.sin(yawRad);
            mz = MathHelper.cos(yawRad);
        }

        for (double dist = 0.25D; dist <= 0.55D; dist += 0.1D) {
            BlockPos edge = new BlockPos(
                    mc().thePlayer.posX + mx * dist,
                    mc().thePlayer.posY - 1.0D,
                    mc().thePlayer.posZ + mz * dist
            );
            if (mc().theWorld.isAirBlock(edge)) {
                return true;
            }
        }
        return false;
    }

    private void setSneakActive(boolean active) {

        int sneakKey = mc().gameSettings.keyBindSneak.getKeyCode();

        if (active) {
            KeyBinding.setKeyBindState(sneakKey, true);
            mc().thePlayer.setSneaking(true);
            if (!sneakPacketActive) {
                mc().thePlayer.sendQueue.addToSendQueue(
                        new C0BPacketEntityAction(mc().thePlayer, C0BPacketEntityAction.Action.START_SNEAKING)
                );
                sneakPacketActive = true;
            }
            return;
        }

        if (!sneakPacketActive) {
            return;
        }

        if (!Keyboard.isKeyDown(sneakKey)) {
            KeyBinding.setKeyBindState(sneakKey, false);
            mc().thePlayer.setSneaking(false);
            mc().thePlayer.sendQueue.addToSendQueue(
                    new C0BPacketEntityAction(mc().thePlayer, C0BPacketEntityAction.Action.STOP_SNEAKING)
            );
        }
        sneakPacketActive = false;
    }

    private BlockPos getUnderFeet() {
        return new BlockPos(
                MathHelper.floor_double(mc().thePlayer.posX),
                MathHelper.floor_double(mc().thePlayer.posY) - 1,
                MathHelper.floor_double(mc().thePlayer.posZ)
        );
    }

    private BlockPos getAheadTarget() {
        float yaw = mc().thePlayer.rotationYaw;
        float forward = mc().thePlayer.moveForward;
        float strafe = mc().thePlayer.moveStrafing;

        if (forward == 0.0F && strafe == 0.0F) {
            return null;
        }

        float direction = yaw;
        if (forward != 0.0F) {
            if (strafe > 0.0F) {
                direction += forward > 0.0F ? -45.0F : 45.0F;
            } else if (strafe < 0.0F) {
                direction += forward > 0.0F ? 45.0F : -45.0F;
            }
            if (forward < 0.0F) {
                direction += 180.0F;
            }
        } else if (strafe > 0.0F) {
            direction -= 90.0F;
        } else if (strafe < 0.0F) {
            direction += 90.0F;
        }

        float rad = (float) Math.toRadians(direction);
        int offsetX = MathHelper.floor_double(-MathHelper.sin(rad));
        int offsetZ = MathHelper.floor_double(MathHelper.cos(rad));

        return getUnderFeet().add(offsetX, 0, offsetZ);
    }

    private void tryPlace(BlockPos targetPos) {
        if (!placeTimer.hasElapsed((long) delay.getValue().doubleValue())) {
            return;
        }

        PlaceInfo info = findPlaceInfo(targetPos);
        if (info == null) {
            return;
        }

        int slot = findBlockSlot();
        if (slot < 0) {
            return;
        }

        ItemStack stack = mc().thePlayer.inventory.mainInventory[slot];
        if (stack == null || !(stack.getItem() instanceof ItemBlock)) {
            return;
        }

        ItemBlock itemBlock = (ItemBlock) stack.getItem();
        if (!itemBlock.canPlaceBlockOnSide(mc().theWorld, info.placeAgainst, info.clickFace, mc().thePlayer, stack)) {
            return;
        }

        if (rotate.getValue()) {
            float[] rots = getRotations(info.hitVec);
            if (rotateSilent.getValue()) {
                serverYaw = mc().thePlayer.rotationYaw;
                serverPitch = mc().thePlayer.rotationPitch;
            }
            mc().thePlayer.rotationYaw = rots[0];
            mc().thePlayer.rotationPitch = rots[1];
        } else if (sneakDescend.getValue()) {
            mc().thePlayer.rotationPitch = 78.0F;
        }

        int prevSlot = mc().thePlayer.inventory.currentItem;
        mc().thePlayer.inventory.currentItem = slot;

        if (mc().playerController.onPlayerRightClick(
                mc().thePlayer,
                mc().theWorld,
                stack,
                info.placeAgainst,
                info.clickFace,
                info.hitVec
        )) {
            mc().thePlayer.swingItem();
            mc().thePlayer.sendQueue.addToSendQueue(new C0APacketAnimation());
            placeTimer.reset();
        }

        if (!keepSlot.getValue()) {
            mc().thePlayer.inventory.currentItem = prevSlot;
        }
    }

    private void restoreView() {
        if (rotate.getValue() && rotateSilent.getValue()) {
            mc().thePlayer.rotationYaw = serverYaw;
            mc().thePlayer.rotationPitch = serverPitch;
        }
    }

    /**
     * Pour placer un bloc dans {@code airPos}, on clique une face d'un bloc solide voisin.
     */
    private PlaceInfo findPlaceInfo(BlockPos airPos) {
        if (!mc().theWorld.isAirBlock(airPos)) {
            return null;
        }

        EnumFacing[] order = {
                EnumFacing.DOWN,
                EnumFacing.NORTH,
                EnumFacing.SOUTH,
                EnumFacing.EAST,
                EnumFacing.WEST,
                EnumFacing.UP
        };

        for (EnumFacing face : order) {
            BlockPos neighbor = airPos.offset(face);
            if (!isSolid(neighbor)) {
                continue;
            }

            EnumFacing clickFace = face.getOpposite();
            Vec3 hit = new Vec3(
                    neighbor.getX() + 0.5D + clickFace.getFrontOffsetX() * 0.5D,
                    neighbor.getY() + 0.5D + clickFace.getFrontOffsetY() * 0.5D,
                    neighbor.getZ() + 0.5D + clickFace.getFrontOffsetZ() * 0.5D
            );
            return new PlaceInfo(neighbor, clickFace, hit);
        }
        return null;
    }

    private boolean isSolid(BlockPos pos) {
        IBlockState state = mc().theWorld.getBlockState(pos);
        Block block = state.getBlock();
        if (block == null || block.getMaterial().isReplaceable()) {
            return false;
        }
        return block.isFullCube() || block.isBlockNormalCube();
    }

    private float[] getRotations(Vec3 hit) {
        double dx = hit.xCoord - mc().thePlayer.posX;
        double dy = hit.yCoord - (mc().thePlayer.posY + mc().thePlayer.getEyeHeight());
        double dz = hit.zCoord - mc().thePlayer.posZ;
        double dist = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.atan2(dz, dx) * 180.0D / Math.PI) - 90.0F;
        float pitch = (float) -(Math.atan2(dy, dist) * 180.0D / Math.PI);
        return new float[]{yaw, MathHelper.clamp_float(pitch, 82.0F, 90.0F)};
    }

    private int findBlockSlot() {
        int best = -1;
        int bestCount = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc().thePlayer.inventory.mainInventory[i];
            if (stack == null || !(stack.getItem() instanceof ItemBlock)) {
                continue;
            }
            Block block = ((ItemBlock) stack.getItem()).getBlock();
            if (block == null || !block.isFullCube()) {
                continue;
            }
            if (stack.stackSize > bestCount) {
                bestCount = stack.stackSize;
                best = i;
            }
        }
        return best;
    }

    private void resetRightClickDelay() {
        try {
            ReflectionHelper.setPrivateValue(
                    Minecraft.class, mc(), 0,
                    "rightClickDelayTimer", "field_71467_ac"
            );
        } catch (Exception ignored) {
        }
    }

    private static final class PlaceInfo {
        private final BlockPos placeAgainst;
        private final EnumFacing clickFace;
        private final Vec3 hitVec;

        private PlaceInfo(BlockPos placeAgainst, EnumFacing clickFace, Vec3 hitVec) {
            this.placeAgainst = placeAgainst;
            this.clickFace = clickFace;
            this.hitVec = hitVec;
        }
    }
}
