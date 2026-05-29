package com.cheetmc.util;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

public final class ReachUtil {

    private ReachUtil() {
    }

    public static void updateEntityReach(double reach) {
        if (Mc.get().thePlayer == null || Mc.get().theWorld == null) {
            return;
        }

        Entity viewer = Mc.get().getRenderViewEntity();
        if (viewer == null) {
            viewer = Mc.get().thePlayer;
        }

        Entity pointed = null;
        Vec3 eyes = viewer.getPositionEyes(1.0F);
        Vec3 look = viewer.getLook(1.0F);
        Vec3 end = eyes.addVector(look.xCoord * reach, look.yCoord * reach, look.zCoord * reach);
        float expand = 1.0F;
        Vec3 hitVec = null;
        double best = reach;

        for (Entity entity : Mc.get().theWorld.loadedEntityList) {
            if (entity == viewer || !entity.canBeCollidedWith()) {
                continue;
            }
            float border = entity.getCollisionBorderSize();
            AxisAlignedBB box = entity.getEntityBoundingBox().expand(border, border, border);
            MovingObjectPosition intercept = box.calculateIntercept(eyes, end);
            if (box.isVecInside(eyes)) {
                if (best >= 0.0D) {
                    pointed = entity;
                    hitVec = intercept == null ? eyes : intercept.hitVec;
                    best = 0.0D;
                }
            } else if (intercept != null) {
                double dist = eyes.distanceTo(intercept.hitVec);
                if (dist < best) {
                    pointed = entity;
                    hitVec = intercept.hitVec;
                    best = dist;
                }
            }
        }

        if (pointed != null && hitVec != null) {
            Mc.get().objectMouseOver = new MovingObjectPosition(pointed, hitVec);
            if (pointed instanceof EntityLivingBase) {
                Mc.get().pointedEntity = pointed;
            }
        }
    }
}
