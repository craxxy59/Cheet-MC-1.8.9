package com.cheetmc.module.impl.movement;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import com.cheetmc.setting.NumberSetting;
import com.cheetmc.util.Timer;
import net.minecraft.network.play.client.C03PacketPlayer;
import org.lwjgl.input.Keyboard;

public class NoFallModule extends Module {

    private final NumberSetting minFall = new NumberSetting("Chute min", 3.0D, 1.0D, 10.0D, 0.5D);
    private final NumberSetting packetDelay = new NumberSetting("Delai ms", 350.0D, 50.0D, 1000.0D, 50.0D);

    private final Timer packetTimer = new Timer();

    public NoFallModule() {
        super("NoFall", "Réduit les dégâts de chute", Category.MOVEMENT, Keyboard.KEY_NONE);
        addSetting(minFall);
        addSetting(packetDelay);
    }

    @Override
    public void onTick() {
        if (mc().thePlayer.onGround || mc().thePlayer.motionY >= 0) {
            return;
        }
        if (mc().thePlayer.fallDistance < minFall.getValue().floatValue()
                || !packetTimer.hasElapsed((long) packetDelay.getValue().doubleValue())) {
            return;
        }

        mc().thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer(true));
        mc().thePlayer.fallDistance = 0.0F;
        packetTimer.reset();
    }
}
