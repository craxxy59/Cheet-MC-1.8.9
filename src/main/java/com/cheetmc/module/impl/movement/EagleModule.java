package com.cheetmc.module.impl.movement;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import org.lwjgl.input.Keyboard;

public class EagleModule extends Module {

    public EagleModule() {
        super("Eagle", "Sneak au bord des blocs (bridge)", Category.MOVEMENT, Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        if (!mc().thePlayer.onGround || mc().thePlayer.isSneaking()) {
            return;
        }
        double yaw = Math.toRadians(mc().thePlayer.rotationYaw);
        double forward = mc().thePlayer.moveForward;
        double strafe = mc().thePlayer.moveStrafing;
        if (forward == 0 && strafe == 0) {
            return;
        }
        double mx = -MathHelper.sin((float) yaw) * forward + MathHelper.cos((float) yaw) * strafe;
        double mz = MathHelper.cos((float) yaw) * forward + MathHelper.sin((float) yaw) * strafe;
        double len = Math.sqrt(mx * mx + mz * mz);
        if (len < 0.01D) {
            return;
        }
        mx /= len;
        mz /= len;
        BlockPos edge = new BlockPos(
                mc().thePlayer.posX + mx * 0.45D,
                mc().thePlayer.posY - 1.0D,
                mc().thePlayer.posZ + mz * 0.45D
        );
        if (mc().theWorld.isAirBlock(edge)) {
            KeyBinding.setKeyBindState(mc().gameSettings.keyBindSneak.getKeyCode(), true);
        }
    }

    @Override
    protected void onDisable() {
        KeyBinding.setKeyBindState(mc().gameSettings.keyBindSneak.getKeyCode(), false);
    }
}
