package com.cheetmc.module.impl.combat;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import com.cheetmc.setting.ModeSetting;
import net.minecraft.network.play.client.C03PacketPlayer;
import org.lwjgl.input.Keyboard;

public class CriticalsModule extends Module {

    private final ModeSetting mode = new ModeSetting("Mode", "Packet", "Packet", "Jump");

    public CriticalsModule() {
        super("Criticals", "Coups critiques (packet ou saut)", Category.COMBAT, Keyboard.KEY_NONE);
        addSetting(mode);
    }

    /** Appelé avant une attaque (ex. KillAura). */
    public void onAttack() {
        if (!isEnabled() || mc().thePlayer == null) {
            return;
        }
        if (!mc().thePlayer.onGround || mc().thePlayer.isOnLadder() || mc().thePlayer.isInWater()) {
            return;
        }

        if ("Jump".equalsIgnoreCase(mode.getValue())) {
            mc().thePlayer.motionY = 0.1D;
            mc().thePlayer.fallDistance = 0.0F;
            return;
        }

        double x = mc().thePlayer.posX;
        double y = mc().thePlayer.posY;
        double z = mc().thePlayer.posZ;
        mc().thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(x, y + 0.0625D, z, false));
        mc().thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(x, y, z, false));
        mc().thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(x, y + 0.0125D, z, false));
        mc().thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(x, y, z, true));
    }
}
