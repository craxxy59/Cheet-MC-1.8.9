package com.cheetmc.module.impl.movement;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import com.cheetmc.setting.NumberSetting;
import org.lwjgl.input.Keyboard;

public class FlyModule extends Module {

    private final NumberSetting flySpeed = new NumberSetting("Vitesse", 0.6D, 0.2D, 2.0D, 0.1D);

    public FlyModule() {
        super("Fly", "Vol créatif (vanilla)", Category.MOVEMENT, Keyboard.KEY_NONE);
        addSetting(flySpeed);
    }

    @Override
    protected void onDisable() {
        if (mc().thePlayer != null) {
            mc().thePlayer.capabilities.isFlying = false;
            mc().thePlayer.capabilities.allowFlying = false;
            mc().thePlayer.noClip = false;
        }
    }

    @Override
    public void onTick() {
        double speed = flySpeed.getValue();
        mc().thePlayer.capabilities.isFlying = true;
        mc().thePlayer.capabilities.allowFlying = true;
        mc().thePlayer.noClip = true;
        mc().thePlayer.motionY = 0;
        mc().thePlayer.fallDistance = 0;

        if (mc().gameSettings.keyBindJump.isKeyDown()) {
            mc().thePlayer.motionY = speed;
        } else if (mc().gameSettings.keyBindSneak.isKeyDown()) {
            mc().thePlayer.motionY = -speed;
        }

        double moveSpeed = speed;
        if (mc().gameSettings.keyBindSprint.isKeyDown()) {
            moveSpeed *= 1.5D;
        }

        mc().thePlayer.motionX = 0;
        mc().thePlayer.motionZ = 0;

        float yaw = mc().thePlayer.rotationYaw;
        float forward = mc().thePlayer.moveForward;
        float strafe = mc().thePlayer.moveStrafing;

        if (forward != 0 || strafe != 0) {
            if (forward != 0) {
                if (strafe > 0) {
                    yaw += forward > 0 ? -45 : 45;
                } else if (strafe < 0) {
                    yaw += forward > 0 ? 45 : -45;
                }
                strafe = 0;
                if (forward > 0) {
                    forward = 1;
                } else if (forward < 0) {
                    forward = -1;
                }
            }
            double rad = Math.toRadians(yaw + 90);
            mc().thePlayer.motionX = forward * moveSpeed * Math.cos(rad) + strafe * moveSpeed * Math.sin(rad);
            mc().thePlayer.motionZ = forward * moveSpeed * Math.sin(rad) - strafe * moveSpeed * Math.cos(rad);
        }
    }
}
