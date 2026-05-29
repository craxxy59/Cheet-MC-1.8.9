package com.cheetmc.module.impl.render;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import com.cheetmc.util.RenderUtil;
import com.cheetmc.util.Timer;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.List;

public class OreESPModule extends Module {

    private static final int SCAN_RADIUS = 24;
    private static final long SCAN_INTERVAL_MS = 2000L;

    private final Timer scanTimer = new Timer();
    private final List<BlockPos> ores = new ArrayList<BlockPos>();

    public OreESPModule() {
        super("OreESP", "Surligne les minerais proches", Category.RENDER, Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        if (!scanTimer.hasElapsed(SCAN_INTERVAL_MS)) {
            return;
        }
        scanTimer.reset();
        ores.clear();
        BlockPos player = new BlockPos(mc().thePlayer.posX, mc().thePlayer.posY, mc().thePlayer.posZ);
        for (int x = -SCAN_RADIUS; x <= SCAN_RADIUS; x++) {
            for (int y = -SCAN_RADIUS; y <= SCAN_RADIUS; y++) {
                for (int z = -SCAN_RADIUS; z <= SCAN_RADIUS; z++) {
                    BlockPos pos = player.add(x, y, z);
                    Block block = mc().theWorld.getBlockState(pos).getBlock();
                    if (isOre(block)) {
                        ores.add(pos);
                    }
                }
            }
        }
    }

    @Override
    public void onRender3D(float partialTicks) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(
                -mc().getRenderManager().viewerPosX,
                -mc().getRenderManager().viewerPosY,
                -mc().getRenderManager().viewerPosZ
        );
        for (BlockPos pos : ores) {
            AxisAlignedBB bb = new AxisAlignedBB(
                    pos.getX(), pos.getY(), pos.getZ(),
                    pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1
            );
            RenderUtil.drawOutlinedBox(bb, 0.2F, 0.9F, 1.0F, 0.9F);
        }
        GlStateManager.popMatrix();
    }

    private boolean isOre(Block block) {
        return block == Blocks.coal_ore || block == Blocks.iron_ore
                || block == Blocks.gold_ore || block == Blocks.diamond_ore
                || block == Blocks.emerald_ore || block == Blocks.lapis_ore
                || block == Blocks.redstone_ore || block == Blocks.lit_redstone_ore
                || block == Blocks.quartz_ore;
    }
}
