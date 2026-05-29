package com.cheetmc.module.impl.misc;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import com.cheetmc.util.Timer;
import org.lwjgl.input.Keyboard;

public class AntiAfkModule extends Module {

    private final Timer timer = new Timer();
    private boolean toggled;

    public AntiAfkModule() {
        super("AntiAFK", "Petits mouvements pour éviter le kick AFK", Category.MISC, Keyboard.KEY_NONE);
    }

    @Override
    public void onTick() {
        if (!timer.hasElapsed(5000L)) {
            return;
        }
        timer.reset();
        toggled = !toggled;
        if (toggled) {
            mc().thePlayer.rotationYaw += 5.0F;
        } else {
            mc().thePlayer.rotationYaw -= 5.0F;
        }
    }
}
