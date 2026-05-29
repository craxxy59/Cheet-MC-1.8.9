package com.cheetmc.module.impl.player;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import com.cheetmc.setting.BooleanSetting;
import com.cheetmc.setting.NumberSetting;
import com.cheetmc.util.Timer;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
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
    private final BooleanSetting ladderBridge = new BooleanSetting("Bridge echelles", false);
    private final NumberSetting ladderDelay = new NumberSetting("Delai echelle ms", 80.0D, 0.0D, 300.0D, 10.0D);

    private final Timer placeTimer = new Timer();
    private final Timer ladderTimer = new Timer();
    private float serverYaw;
    private float serverPitch;
    private boolean sneakPacketActive;

    private static final int BRIDGE_PHASE_BLOCK = 0;
    private static final int BRIDGE_PHASE_WAIT = 1;
    private static final int BRIDGE_PHASE_LADDER = 2;

    private int bridgePhase = BRIDGE_PHASE_BLOCK;
    private int bridgeBlockCount;
    private int bridgeWaitTicks;
    private BlockPos lastBridgeBlock;
    private BlockPos lastStandingBlock;

    public ScaffoldModule() {
        super("Scaffold", "Pose des blocs sous tes pieds / devant", Category.PLAYER, Keyboard.KEY_NONE);
        addSetting(delay);
        addSetting(rotate);
        addSetting(rotateSilent);
        addSetting(tower);
        addSetting(keepSlot);
        addSetting(sneakDescend);
        addSetting(sneakEdgeOnly);
        addSetting(ladderBridge);
        addSetting(ladderDelay);
    }

    @Override
    protected void onEnable() {
        resetBridgeState();
        if (mc().thePlayer != null) {
            serverYaw = mc().thePlayer.rotationYaw;
            serverPitch = mc().thePlayer.rotationPitch;
        }
    }

    @Override
    protected void onDisable() {
        setSneakActive(false);
        resetBridgeState();
    }

    private void resetBridgeState() {
        bridgePhase = BRIDGE_PHASE_BLOCK;
        bridgeBlockCount = 0;
        bridgeWaitTicks = 0;
        lastBridgeBlock = null;
        lastStandingBlock = null;
        placeTimer.reset();
        ladderTimer.reset();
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
            if (ladderBridge.getValue()) {
                runLadderBridge();
            } else {
                tryPlace(getUnderFeet());
            }
            restoreView();
            return;
        }

        if (ladderBridge.getValue()) {
            runLadderBridge();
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

    /**
     * Bridge : 1 bloc, pause, échelle (1 sur 2), puis bloc suivant.
     * Ne pose jamais un nouveau bloc tant que l'échelle n'est pas posée.
     */
    private void runLadderBridge() {
        long blockDelayMs = Math.max((long) delay.getValue().doubleValue(), 50L);
        long ladderDelayMs = Math.max((long) ladderDelay.getValue().doubleValue(), 80L);

        if (bridgePhase == BRIDGE_PHASE_BLOCK) {
            if (!placeTimer.hasElapsed(blockDelayMs)) {
                return;
            }
            BlockPos target = getBridgeBlockTarget();
            if (target == null || !tryPlaceBridgeBlock(target)) {
                return;
            }
            lastBridgeBlock = target;
            lastStandingBlock = getUnderFeet();
            bridgeBlockCount++;
            placeTimer.reset();

            if (bridgeBlockCount % 2 == 1) {
                bridgePhase = BRIDGE_PHASE_WAIT;
                bridgeWaitTicks = 0;
            }
            return;
        }

        if (bridgePhase == BRIDGE_PHASE_WAIT) {
            bridgeWaitTicks++;
            if (bridgeWaitTicks < 2) {
                return;
            }
            if (!canAttachLadder(lastBridgeBlock) && bridgeWaitTicks < 12) {
                return;
            }
            bridgePhase = BRIDGE_PHASE_LADDER;
            ladderTimer.reset();
            return;
        }

        if (!ladderTimer.hasElapsed(ladderDelayMs)) {
            return;
        }
        if (tryPlaceLadderOnBridge()) {
            ladderTimer.reset();
            placeTimer.reset();
            bridgePhase = BRIDGE_PHASE_BLOCK;
        }
    }

    private boolean tryPlaceBridgeBlock(BlockPos targetPos) {
        if (!mc().theWorld.isAirBlock(targetPos)) {
            return false;
        }
        PlaceInfo info = findPlaceInfo(targetPos);
        if (info == null) {
            return false;
        }
        int slot = findBlockSlot();
        if (slot < 0) {
            return false;
        }
        ItemStack stack = mc().thePlayer.inventory.mainInventory[slot];
        if (stack == null || !(stack.getItem() instanceof ItemBlock)) {
            return false;
        }
        ItemBlock itemBlock = (ItemBlock) stack.getItem();
        if (!itemBlock.canPlaceBlockOnSide(mc().theWorld, info.placeAgainst, info.clickFace, mc().thePlayer, stack)) {
            return false;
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
        return placeStackOnFace(stack, slot, info.placeAgainst, info.clickFace, info.hitVec, false);
    }

    /** Air sous les pieds ou devant (mouvement ou regard si immobile). */
    private BlockPos getBridgeBlockTarget() {
        BlockPos under = getUnderFeet();
        if (mc().theWorld.isAirBlock(under)) {
            return under;
        }

        double[] dir = getBridgeDirection();
        if (dir == null) {
            return null;
        }

        BlockPos ahead = new BlockPos(
                MathHelper.floor_double(mc().thePlayer.posX + dir[0]),
                under.getY(),
                MathHelper.floor_double(mc().thePlayer.posZ + dir[1])
        );
        if (mc().theWorld.isAirBlock(ahead)) {
            return ahead;
        }

        ahead = new BlockPos(
                MathHelper.floor_double(mc().thePlayer.posX + dir[0] * 0.6D),
                under.getY(),
                MathHelper.floor_double(mc().thePlayer.posZ + dir[1] * 0.6D)
        );
        return mc().theWorld.isAirBlock(ahead) ? ahead : null;
    }

    /** Direction horizontale du bridge [mx, mz] normalisée. */
    private double[] getBridgeDirection() {
        float yawRad = (float) Math.toRadians(mc().thePlayer.rotationYaw);
        float forward = mc().thePlayer.moveForward;
        float strafe = mc().thePlayer.moveStrafing;
        double mx;
        double mz;

        if (forward != 0.0F || strafe != 0.0F) {
            mx = -MathHelper.sin(yawRad) * forward + MathHelper.cos(yawRad) * strafe;
            mz = MathHelper.cos(yawRad) * forward + MathHelper.sin(yawRad) * strafe;
        } else {
            mx = -MathHelper.sin(yawRad);
            mz = MathHelper.cos(yawRad);
        }

        double len = Math.sqrt(mx * mx + mz * mz);
        if (len < 0.01D) {
            return null;
        }
        return new double[]{mx / len, mz / len};
    }

    private EnumFacing getBridgeFacing() {
        double[] dir = getBridgeDirection();
        if (dir == null) {
            return mc().thePlayer.getHorizontalFacing();
        }
        if (Math.abs(dir[0]) > Math.abs(dir[1])) {
            return dir[0] > 0.0D ? EnumFacing.EAST : EnumFacing.WEST;
        }
        return dir[1] > 0.0D ? EnumFacing.SOUTH : EnumFacing.NORTH;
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

    /**
     * Échelle sur la face du nouveau bloc côté "chemin" (vers le bloc où tu étais debout),
     * pas côté vide.
     */
    private boolean tryPlaceLadderOnBridge() {
        BlockPos placed = resolvePlacedBlock();
        if (placed == null) {
            return false;
        }

        EnumFacing ladderFace = pickLadderFace(placed);
        if (ladderFace == null) {
            return false;
        }

        if (tryPlaceLadderAt(placed, ladderFace)) {
            return true;
        }

        BlockPos standing = getUnderFeet();
        if (canAttachLadder(standing) && !standing.equals(placed)) {
            EnumFacing fromStanding = getHorizontalFacingBetween(standing, placed);
            if (fromStanding != null) {
                return tryPlaceLadderAt(standing, fromStanding);
            }
        }
        return false;
    }

    private BlockPos resolvePlacedBlock() {
        if (lastBridgeBlock != null && canAttachLadder(lastBridgeBlock)) {
            return lastBridgeBlock;
        }
        BlockPos target = getBridgeBlockTarget();
        if (target != null) {
            BlockPos behind = target.offset(getBridgeFacing().getOpposite());
            if (canAttachLadder(behind)) {
                return behind;
            }
        }
        BlockPos under = getUnderFeet();
        return canAttachLadder(under) ? under : null;
    }

    /** Face du bloc posé vers le support (où tu marchais avant le placement). */
    private EnumFacing pickLadderFace(BlockPos placed) {
        BlockPos anchor = lastStandingBlock;
        if (anchor == null || !canAttachLadder(anchor) || anchor.equals(placed)) {
            anchor = getUnderFeet();
        }

        if (canAttachLadder(anchor) && !anchor.equals(placed)) {
            EnumFacing towardAnchor = getHorizontalFacingBetween(placed, anchor);
            if (towardAnchor != null && mc().theWorld.isAirBlock(placed.offset(towardAnchor))) {
                return towardAnchor;
            }
        }

        EnumFacing towardPlayer = getHorizontalFacingToPlayer(placed);
        if (mc().theWorld.isAirBlock(placed.offset(towardPlayer))) {
            return towardPlayer;
        }

        EnumFacing inner = getBridgeFacing().getOpposite();
        if (mc().theWorld.isAirBlock(placed.offset(inner))) {
            return inner;
        }

        for (EnumFacing face : new EnumFacing[]{
                EnumFacing.NORTH, EnumFacing.SOUTH, EnumFacing.EAST, EnumFacing.WEST
        }) {
            if (face == getBridgeFacing()) {
                continue;
            }
            if (mc().theWorld.isAirBlock(placed.offset(face))) {
                return face;
            }
        }
        return null;
    }

    private EnumFacing getHorizontalFacingBetween(BlockPos from, BlockPos to) {
        int dx = to.getX() - from.getX();
        int dz = to.getZ() - from.getZ();
        if (dx == 0 && dz == 0) {
            return null;
        }
        if (Math.abs(dx) >= Math.abs(dz)) {
            return dx > 0 ? EnumFacing.EAST : EnumFacing.WEST;
        }
        return dz > 0 ? EnumFacing.SOUTH : EnumFacing.NORTH;
    }

    private EnumFacing getHorizontalFacingToPlayer(BlockPos from) {
        double dx = mc().thePlayer.posX - (from.getX() + 0.5D);
        double dz = mc().thePlayer.posZ - (from.getZ() + 0.5D);
        if (Math.abs(dx) >= Math.abs(dz)) {
            return dx > 0.0D ? EnumFacing.EAST : EnumFacing.WEST;
        }
        return dz > 0.0D ? EnumFacing.SOUTH : EnumFacing.NORTH;
    }

    private boolean tryPlaceLadderAt(BlockPos pillar, EnumFacing ladderFace) {
        BlockPos ladderAir = pillar.offset(ladderFace);
        if (!mc().theWorld.isAirBlock(ladderAir)) {
            return false;
        }

        Vec3 hit = new Vec3(
                pillar.getX() + 0.5D + ladderFace.getFrontOffsetX() * 0.5D,
                pillar.getY() + 0.5D + ladderFace.getFrontOffsetY() * 0.5D,
                pillar.getZ() + 0.5D + ladderFace.getFrontOffsetZ() * 0.5D
        );

        int slot = findLadderSlot();
        if (slot < 0) {
            return false;
        }

        ItemStack stack = mc().thePlayer.inventory.mainInventory[slot];
        if (stack == null || stack.getItem() != Item.getItemFromBlock(Blocks.ladder)) {
            return false;
        }

        ItemBlock itemLadder = (ItemBlock) stack.getItem();
        if (!itemLadder.canPlaceBlockOnSide(mc().theWorld, pillar, ladderFace, mc().thePlayer, stack)) {
            return false;
        }

        if (rotate.getValue()) {
            float[] rots = getRotationsForLadder(hit);
            if (rotateSilent.getValue()) {
                serverYaw = mc().thePlayer.rotationYaw;
                serverPitch = mc().thePlayer.rotationPitch;
            }
            mc().thePlayer.rotationYaw = rots[0];
            mc().thePlayer.rotationPitch = rots[1];
        }

        return placeStackOnFace(stack, slot, pillar, ladderFace, hit, false);
    }

    private boolean canAttachLadder(BlockPos pos) {
        if (pos == null) {
            return false;
        }
        Block block = mc().theWorld.getBlockState(pos).getBlock();
        return block != null && block.isFullCube();
    }

    private boolean tryPlace(BlockPos targetPos) {
        if (!placeTimer.hasElapsed((long) delay.getValue().doubleValue())) {
            return false;
        }

        PlaceInfo info = findPlaceInfo(targetPos);
        if (info == null) {
            return false;
        }

        int slot = findBlockSlot();
        if (slot < 0) {
            return false;
        }

        ItemStack stack = mc().thePlayer.inventory.mainInventory[slot];
        if (stack == null || !(stack.getItem() instanceof ItemBlock)) {
            return false;
        }

        ItemBlock itemBlock = (ItemBlock) stack.getItem();
        if (!itemBlock.canPlaceBlockOnSide(mc().theWorld, info.placeAgainst, info.clickFace, mc().thePlayer, stack)) {
            return false;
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

        return placeStackOnFace(stack, slot, info.placeAgainst, info.clickFace, info.hitVec);
    }

    private boolean placeStackOnFace(ItemStack stack, int slot, BlockPos placeAgainst, EnumFacing clickFace, Vec3 hit) {
        return placeStackOnFace(stack, slot, placeAgainst, clickFace, hit, true);
    }

    private boolean placeStackOnFace(
            ItemStack stack, int slot, BlockPos placeAgainst, EnumFacing clickFace, Vec3 hit, boolean resetPlaceTimer) {
        int prevSlot = mc().thePlayer.inventory.currentItem;
        mc().thePlayer.inventory.currentItem = slot;

        boolean placed = mc().playerController.onPlayerRightClick(
                mc().thePlayer,
                mc().theWorld,
                stack,
                placeAgainst,
                clickFace,
                hit
        );

        if (placed) {
            mc().thePlayer.swingItem();
            mc().thePlayer.sendQueue.addToSendQueue(new C0APacketAnimation());
            if (resetPlaceTimer) {
                placeTimer.reset();
            }
        }

        if (!keepSlot.getValue()) {
            mc().thePlayer.inventory.currentItem = prevSlot;
        }
        return placed;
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
        return block.isFullCube() || block.isBlockNormalCube() || block == Blocks.ladder;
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

    private float[] getRotationsForLadder(Vec3 hit) {
        double dx = hit.xCoord - mc().thePlayer.posX;
        double dy = hit.yCoord - (mc().thePlayer.posY + mc().thePlayer.getEyeHeight());
        double dz = hit.zCoord - mc().thePlayer.posZ;
        double dist = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.atan2(dz, dx) * 180.0D / Math.PI) - 90.0F;
        float pitch = (float) -(Math.atan2(dy, dist) * 180.0D / Math.PI);
        return new float[]{yaw, MathHelper.clamp_float(pitch, 40.0F, 85.0F)};
    }

    private int findLadderSlot() {
        int best = -1;
        int bestCount = -1;
        Item ladderItem = Item.getItemFromBlock(Blocks.ladder);
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc().thePlayer.inventory.mainInventory[i];
            if (stack == null || stack.getItem() != ladderItem) {
                continue;
            }
            if (stack.stackSize > bestCount) {
                bestCount = stack.stackSize;
                best = i;
            }
        }
        return best;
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
            if (block == null || block == Blocks.ladder || !block.isFullCube()) {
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
