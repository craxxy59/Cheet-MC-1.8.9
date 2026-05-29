package com.cheetmc.module.impl.combat;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import com.cheetmc.util.EntityUtil;
import com.cheetmc.util.RandomUtil;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class AimAssistModule extends Module {

    private static final double RANGE = 4.0D;

    public AimAssistModule() {
        super("AimAssist", "Aide à viser (uniquement en attaquant)", Category.COMBAT, Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        if (mc().currentScreen != null || !Mouse.isButtonDown(0)) {
            return;
        }

        EntityLivingBase target = EntityUtil.getClosestEnemy(RANGE);
        if (target == null) {
            return;
        }

        double dx = target.posX - mc().thePlayer.posX;
        double dy = (target.posY + target.getEyeHeight() * 0.9D)
                - (mc().thePlayer.posY + mc().thePlayer.getEyeHeight());
        double dz = target.posZ - mc().thePlayer.posZ;
        double dist = MathHelper.sqrt_double(dx * dx + dz * dz);

        float targetYaw = (float) (Math.atan2(dz, dx) * 180.0D / Math.PI) - 90.0F;
        float targetPitch = (float) -(Math.atan2(dy, dist) * 180.0D / Math.PI);

        float smooth = RandomUtil.nextFloat(10.0F, 16.0F);
        mc().thePlayer.rotationYaw = smoothAngle(mc().thePlayer.rotationYaw, targetYaw, smooth);
        mc().thePlayer.rotationPitch = smoothAngle(mc().thePlayer.rotationPitch, targetPitch, smooth);
    }

    private float smoothAngle(float current, float target, float speed) {
        float diff = MathHelper.wrapAngleTo180_float(target - current);
        return current + diff / speed;
    }
}
