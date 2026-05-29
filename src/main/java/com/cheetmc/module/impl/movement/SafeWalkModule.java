package com.cheetmc.module.impl.movement;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import org.lwjgl.input.Keyboard;

public class SafeWalkModule extends Module {

    public SafeWalkModule() {
        super("SafeWalk", "Empêche de tomber des bords", Category.MOVEMENT, Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        if (!mc().thePlayer.onGround || mc().thePlayer.isSneaking()) {
            return;
        }
        double x = mc().thePlayer.posX;
        double z = mc().thePlayer.posZ;
        double yaw = Math.toRadians(mc().thePlayer.rotationYaw);
        double forward = mc().thePlayer.moveForward;
        double strafe = mc().thePlayer.moveStrafing;

        if (forward == 0 && strafe == 0) {
            return;
        }

        double motionX = -MathHelper.sin((float) yaw) * forward + MathHelper.cos((float) yaw) * strafe;
        double motionZ = MathHelper.cos((float) yaw) * forward + MathHelper.sin((float) yaw) * strafe;
        double len = Math.sqrt(motionX * motionX + motionZ * motionZ);
        if (len < 0.01D) {
            return;
        }
        motionX /= len;
        motionZ /= len;

        double nextX = x + motionX * 0.3D;
        double nextZ = z + motionZ * 0.3D;
        BlockPos below = new BlockPos(nextX, mc().thePlayer.posY - 1.0D, nextZ);

        if (mc().theWorld.isAirBlock(below)) {
            mc().thePlayer.motionX = 0;
            mc().thePlayer.motionZ = 0;
            mc().thePlayer.moveForward = 0;
            mc().thePlayer.moveStrafing = 0;
        }
    }
}
