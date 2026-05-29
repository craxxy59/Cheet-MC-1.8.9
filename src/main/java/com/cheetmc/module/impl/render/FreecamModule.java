package com.cheetmc.module.impl.render;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import org.lwjgl.input.Keyboard;

public class FreecamModule extends Module {

    private double savedX;
    private double savedY;
    private double savedZ;
    private float savedYaw;
    private float savedPitch;

    public FreecamModule() {
        super("Freecam", "Caméra libre (corps immobile)", Category.RENDER, Keyboard.KEY_NONE);
    }

    @Override
    protected void onEnable() {
        savedX = mc().thePlayer.posX;
        savedY = mc().thePlayer.posY;
        savedZ = mc().thePlayer.posZ;
        savedYaw = mc().thePlayer.rotationYaw;
        savedPitch = mc().thePlayer.rotationPitch;
        mc().thePlayer.noClip = true;
        mc().thePlayer.capabilities.isFlying = true;
        mc().thePlayer.capabilities.allowFlying = true;
    }

    @Override
    protected void onDisable() {
        if (mc().thePlayer == null) {
            return;
        }
        mc().thePlayer.setPosition(savedX, savedY, savedZ);
        mc().thePlayer.rotationYaw = savedYaw;
        mc().thePlayer.rotationPitch = savedPitch;
        mc().thePlayer.noClip = false;
        mc().thePlayer.capabilities.isFlying = false;
        mc().thePlayer.capabilities.allowFlying = false;
        mc().thePlayer.motionX = 0;
        mc().thePlayer.motionY = 0;
        mc().thePlayer.motionZ = 0;
    }

    @Override
    public void onTick() {
        mc().thePlayer.motionX = 0;
        mc().thePlayer.motionY = 0;
        mc().thePlayer.motionZ = 0;
        mc().thePlayer.fallDistance = 0;

        double speed = 0.5D;
        if (mc().gameSettings.keyBindSprint.isKeyDown()) {
            speed = 1.2D;
        }
        if (mc().gameSettings.keyBindJump.isKeyDown()) {
            mc().thePlayer.motionY = speed;
        } else if (mc().gameSettings.keyBindSneak.isKeyDown()) {
            mc().thePlayer.motionY = -speed;
        }

        float yaw = mc().thePlayer.rotationYaw;
        float forward = mc().thePlayer.moveForward;
        float strafe = mc().thePlayer.moveStrafing;
        if (forward != 0 || strafe != 0) {
            double rad = Math.toRadians(yaw + 90);
            mc().thePlayer.motionX = forward * speed * Math.cos(rad) + strafe * speed * Math.sin(rad);
            mc().thePlayer.motionZ = forward * speed * Math.sin(rad) - strafe * speed * Math.cos(rad);
        }
    }
}
