package com.cheetmc.module.impl.player;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import com.cheetmc.setting.BooleanSetting;
import com.cheetmc.setting.NumberSetting;
import com.cheetmc.util.Timer;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import org.lwjgl.input.Keyboard;

public class ScaffoldModule extends Module {

    private final NumberSetting delay = new NumberSetting("Delai ms", 50.0D, 0.0D, 200.0D, 10.0D);
    private final BooleanSetting rotate = new BooleanSetting("Rotation", true);
    private final BooleanSetting tower = new BooleanSetting("Tower", false);

    private final Timer placeTimer = new Timer();

    public ScaffoldModule() {
        super("Scaffold", "Pose des blocs sous tes pieds / devant", Category.PLAYER, Keyboard.KEY_NONE);
        addSetting(delay);
        addSetting(rotate);
        addSetting(tower);
    }

    @Override
    public void onTick() {
        if (mc().currentScreen != null || mc().thePlayer == null) {
            return;
        }

        if (tower.getValue() && mc().gameSettings.keyBindJump.isKeyDown()) {
            placeTower();
            return;
        }

        if (mc().thePlayer.onGround && mc().thePlayer.moveForward == 0 && mc().thePlayer.moveStrafing == 0) {
            return;
        }

        BlockPos target = getTargetPosition();
        if (target == null) {
            return;
        }

        placeBlock(target);
    }

    private BlockPos getTargetPosition() {
        BlockPos under = new BlockPos(mc().thePlayer.posX, mc().thePlayer.posY - 1.0D, mc().thePlayer.posZ);
        if (canPlaceAt(under)) {
            return under;
        }

        float yaw = mc().thePlayer.rotationYaw;
        float forward = mc().thePlayer.moveForward;
        float strafe = mc().thePlayer.moveStrafing;
        if (forward == 0 && strafe == 0) {
            return null;
        }

        double rad = Math.toRadians(yaw + 90.0F);
        double mx = forward * Math.cos(rad) + strafe * Math.sin(rad);
        double mz = forward * Math.sin(rad) - strafe * Math.cos(rad);
        double len = Math.sqrt(mx * mx + mz * mz);
        if (len < 0.01D) {
            return null;
        }
        mx /= len;
        mz /= len;

        BlockPos ahead = new BlockPos(
                mc().thePlayer.posX + mx * 0.6D,
                mc().thePlayer.posY - 1.0D,
                mc().thePlayer.posZ + mz * 0.6D
        );
        if (canPlaceAt(ahead)) {
            return ahead;
        }
        return null;
    }

    private void placeTower() {
        BlockPos under = new BlockPos(mc().thePlayer.posX, mc().thePlayer.posY - 1.0D, mc().thePlayer.posZ);
        placeBlock(under);
    }

    private boolean canPlaceAt(BlockPos pos) {
        if (!mc().theWorld.isAirBlock(pos)) {
            return false;
        }
        BlockPos below = pos.down();
        IBlockState belowState = mc().theWorld.getBlockState(below);
        Block belowBlock = belowState.getBlock();
        return belowBlock != null && belowBlock.getMaterial().isSolid() && belowBlock.isFullCube();
    }

    private void placeBlock(BlockPos pos) {
        if (!placeTimer.hasElapsed((long) delay.getValue().doubleValue())) {
            return;
        }

        int slot = findBlockSlot();
        if (slot < 0) {
            return;
        }

        EnumFacing facing = EnumFacing.UP;
        BlockPos placeAgainst = pos.down();
        if (!mc().theWorld.isAirBlock(placeAgainst)) {
            facing = EnumFacing.UP;
        } else {
            for (EnumFacing side : EnumFacing.HORIZONTALS) {
                BlockPos neighbor = pos.offset(side);
                if (!mc().theWorld.isAirBlock(neighbor)) {
                    placeAgainst = neighbor;
                    facing = side.getOpposite();
                    break;
                }
            }
        }

        if (rotate.getValue()) {
            float[] rotations = getRotations(placeAgainst, facing);
            mc().thePlayer.rotationYaw = rotations[0];
            mc().thePlayer.rotationPitch = rotations[1];
        }

        int prev = mc().thePlayer.inventory.currentItem;
        mc().thePlayer.inventory.currentItem = slot;
        ItemStack stack = mc().thePlayer.inventory.getCurrentItem();

        Vec3 hit = new Vec3(
                placeAgainst.getX() + 0.5D + facing.getFrontOffsetX() * 0.5D,
                placeAgainst.getY() + 0.5D + facing.getFrontOffsetY() * 0.5D,
                placeAgainst.getZ() + 0.5D + facing.getFrontOffsetZ() * 0.5D
        );

        if (mc().playerController.onPlayerRightClick(
                mc().thePlayer, mc().theWorld, stack, placeAgainst, facing, hit)) {
            mc().thePlayer.sendQueue.addToSendQueue(new C0APacketAnimation());
            placeTimer.reset();
        }

        mc().thePlayer.inventory.currentItem = prev;
    }

    private float[] getRotations(BlockPos pos, EnumFacing facing) {
        double x = pos.getX() + 0.5D - facing.getFrontOffsetX() * 0.5D;
        double y = pos.getY() + 0.5D - facing.getFrontOffsetY() * 0.5D;
        double z = pos.getZ() + 0.5D - facing.getFrontOffsetZ() * 0.5D;
        double dx = x - mc().thePlayer.posX;
        double dy = y - (mc().thePlayer.posY + mc().thePlayer.getEyeHeight());
        double dz = z - mc().thePlayer.posZ;
        double dist = MathHelper.sqrt_double(dx * dx + dz * dz);
        float yaw = (float) (Math.atan2(dz, dx) * 180.0D / Math.PI) - 90.0F;
        float pitch = (float) -(Math.atan2(dy, dist) * 180.0D / Math.PI);
        return new float[]{yaw, pitch};
    }

    private int findBlockSlot() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc().thePlayer.inventory.mainInventory[i];
            if (stack != null && stack.getItem() instanceof ItemBlock) {
                Block block = ((ItemBlock) stack.getItem()).getBlock();
                if (block != null && block.isFullCube()) {
                    return i;
                }
            }
        }
        return -1;
    }
}
