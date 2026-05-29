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

public class ESPModule extends Module {

    public ESPModule() {
        super("ESP", "Boîtes autour des entités", Category.RENDER, Keyboard.KEY_NONE);
    }

    @Override
    public void onRender3D(float partialTicks) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(
                -mc().getRenderManager().viewerPosX,
                -mc().getRenderManager().viewerPosY,
                -mc().getRenderManager().viewerPosZ
        );

        for (Entity entity : mc().theWorld.loadedEntityList) {
            if (!(entity instanceof EntityLivingBase)) {
                continue;
            }
            EntityLivingBase living = (EntityLivingBase) entity;
            if (!EntityUtil.isValidTarget(living) && !(living instanceof EntityPlayer)) {
                continue;
            }
            if (living == mc().thePlayer) {
                continue;
            }

            float r = living instanceof EntityPlayer ? 1.0F : 0.2F;
            float g = living instanceof EntityPlayer ? 0.2F : 1.0F;
            float b = 0.2F;
            RenderUtil.drawEntityBox(living, partialTicks, r, g, b, 1.0F);
        }

        GlStateManager.popMatrix();
    }
}
