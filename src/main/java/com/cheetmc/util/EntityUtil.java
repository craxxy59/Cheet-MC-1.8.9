package com.cheetmc.util;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;

import java.util.Comparator;
import java.util.List;

public final class EntityUtil {

    private EntityUtil() {
    }

    public static EntityLivingBase getClosestEnemy(double range) {
        EntityLivingBase closest = null;
        double best = range;

        List<Entity> entities = Mc.get().theWorld.loadedEntityList;
        for (Entity entity : entities) {
            if (!(entity instanceof EntityLivingBase)) {
                continue;
            }
            EntityLivingBase living = (EntityLivingBase) entity;
            if (living == Mc.get().thePlayer || living.isDead) {
                continue;
            }
            if (!isValidTarget(living)) {
                continue;
            }
            double dist = Mc.get().thePlayer.getDistanceToEntity(living);
            if (dist <= best) {
                best = dist;
                closest = living;
            }
        }
        return closest;
    }

    public static boolean isValidTarget(EntityLivingBase entity) {
        if (entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entity;
            return player != Mc.get().thePlayer && !player.isDead;
        }
        return entity instanceof EntityMob || entity instanceof EntityAnimal;
    }

    public static Comparator<EntityLivingBase> distanceComparator() {
        return new Comparator<EntityLivingBase>() {
            @Override
            public int compare(EntityLivingBase a, EntityLivingBase b) {
                double da = Mc.get().thePlayer.getDistanceToEntity(a);
                double db = Mc.get().thePlayer.getDistanceToEntity(b);
                return Double.compare(da, db);
            }
        };
    }
}
