package com.cheetmc.module.impl.combat;

import com.cheetmc.client.CheetClient;
import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import com.cheetmc.setting.NumberSetting;
import com.cheetmc.util.EntityUtil;
import com.cheetmc.util.RandomUtil;
import com.cheetmc.util.Timer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import org.lwjgl.input.Keyboard;

public class KillAuraModule extends Module {

    private final NumberSetting range = new NumberSetting("Portee", 3.8D, 3.0D, 6.0D, 0.1D);
    private final NumberSetting fov = new NumberSetting("FOV", 75.0D, 30.0D, 180.0D, 5.0D);
    private final NumberSetting delayMin = new NumberSetting("Delai min", 380.0D, 100.0D, 1000.0D, 10.0D);
    private final NumberSetting delayMax = new NumberSetting("Delai max", 520.0D, 100.0D, 1000.0D, 10.0D);

    private final Timer attackTimer = new Timer();
    private long nextAttackDelayMs = 420L;

    public KillAuraModule() {
        super("KillAura", "Attaque auto configurable", Category.COMBAT, Keyboard.KEY_NONE);
        addSetting(range);
        addSetting(fov);
        addSetting(delayMin);
        addSetting(delayMax);
    }

    @Override
    public void onTick() {
        if (mc().currentScreen != null || mc().thePlayer.isUsingItem()) {
            return;
        }

        double attackRange = range.getValue();
        Module reach = CheetClient.INSTANCE.getModuleManager().getModuleByName("Reach");
        if (reach instanceof ReachModule && reach.isEnabled()) {
            attackRange = Math.max(attackRange, ((ReachModule) reach).getDistance());
        }

        EntityLivingBase target = EntityUtil.getClosestEnemy(attackRange);
        if (target == null || !attackTimer.hasElapsed(nextAttackDelayMs)) {
            return;
        }
        if (!isInFov(target, (float) fov.getValue().doubleValue())) {
            return;
        }

        Module criticals = CheetClient.INSTANCE.getModuleManager().getModuleByName("Criticals");
        if (criticals instanceof CriticalsModule && criticals.isEnabled()) {
            ((CriticalsModule) criticals).onAttack();
        }

        mc().playerController.attackEntity(mc().thePlayer, target);

        attackTimer.reset();
        long min = (long) Math.min(delayMin.getValue(), delayMax.getValue());
        long max = (long) Math.max(delayMin.getValue(), delayMax.getValue());
        nextAttackDelayMs = RandomUtil.nextLong(min, max);
    }

    private boolean isInFov(EntityLivingBase target, float fovDeg) {
        double dx = target.posX - mc().thePlayer.posX;
        double dz = target.posZ - mc().thePlayer.posZ;
        float targetYaw = (float) (Math.atan2(dz, dx) * 180.0D / Math.PI) - 90.0F;
        float diff = MathHelper.wrapAngleTo180_float(targetYaw - mc().thePlayer.rotationYaw);
        return Math.abs(diff) <= fovDeg * 0.5F;
    }
}
