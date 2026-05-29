package com.cheetmc.module.impl.render;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import com.cheetmc.util.EntityUtil;
import com.cheetmc.util.RenderUtil;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.input.Keyboard;

public class TracersModule extends Module {

    public TracersModule() {
        super("Tracers", "Lignes vers les entités", Category.RENDER, Keyboard.KEY_NONE);
    }

    @Override
    public void onRender3D(float partialTicks) {
        double viewerX = mc().getRenderManager().viewerPosX;
        double viewerY = mc().getRenderManager().viewerPosY;
        double viewerZ = mc().getRenderManager().viewerPosZ;

        double startX = mc().thePlayer.lastTickPosX
                + (mc().thePlayer.posX - mc().thePlayer.lastTickPosX) * partialTicks
                - viewerX;
        double startY = mc().thePlayer.lastTickPosY
                + (mc().thePlayer.posY - mc().thePlayer.lastTickPosY) * partialTicks
                + mc().thePlayer.getEyeHeight()
                - viewerY;
        double startZ = mc().thePlayer.lastTickPosZ
                + (mc().thePlayer.posZ - mc().thePlayer.lastTickPosZ) * partialTicks
                - viewerZ;

        GlStateManager.pushMatrix();

        for (Entity entity : mc().theWorld.loadedEntityList) {
            if (!(entity instanceof EntityLivingBase)) {
                continue;
            }
            EntityLivingBase living = (EntityLivingBase) entity;
            if (living == mc().thePlayer || living.isDead) {
                continue;
            }
            if (!EntityUtil.isValidTarget(living) && !(living instanceof EntityPlayer)) {
                continue;
            }

            double endX = living.lastTickPosX + (living.posX - living.lastTickPosX) * partialTicks - viewerX;
            double endY = living.lastTickPosY + (living.posY - living.lastTickPosY) * partialTicks
                    + living.height * 0.5D - viewerY;
            double endZ = living.lastTickPosZ + (living.posZ - living.lastTickPosZ) * partialTicks - viewerZ;

            float r = living instanceof EntityPlayer ? 1.0F : 0.3F;
            float g = living instanceof EntityPlayer ? 0.3F : 1.0F;
            float b = 0.3F;
            RenderUtil.drawLine(startX, startY, startZ, endX, endY, endZ, r, g, b, 0.9F);
        }

        GlStateManager.popMatrix();
    }
}
