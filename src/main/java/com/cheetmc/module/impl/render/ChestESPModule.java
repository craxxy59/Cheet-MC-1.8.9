package com.cheetmc.module.impl.render;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import com.cheetmc.util.RenderUtil;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityEnderChest;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import org.lwjgl.input.Keyboard;

public class ChestESPModule extends Module {

    public ChestESPModule() {
        super("ChestESP", "Boîtes autour des coffres", Category.RENDER, Keyboard.KEY_NONE);
    }

    @Override
    public void onRender3D(float partialTicks) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(
                -mc().getRenderManager().viewerPosX,
                -mc().getRenderManager().viewerPosY,
                -mc().getRenderManager().viewerPosZ
        );

        for (TileEntity tile : mc().theWorld.loadedTileEntityList) {
            if (!(tile instanceof TileEntityChest) && !(tile instanceof TileEntityEnderChest)) {
                continue;
            }
            BlockPos pos = tile.getPos();
            AxisAlignedBB bb = new AxisAlignedBB(
                    pos.getX(), pos.getY(), pos.getZ(),
                    pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1
            );
            float r = tile instanceof TileEntityEnderChest ? 0.6F : 1.0F;
            float g = tile instanceof TileEntityEnderChest ? 0.2F : 0.7F;
            RenderUtil.drawOutlinedBox(bb, r, g, 0.2F, 0.85F);
        }

        GlStateManager.popMatrix();
    }
}
