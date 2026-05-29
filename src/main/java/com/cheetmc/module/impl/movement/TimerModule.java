package com.cheetmc.module.impl.movement;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import com.cheetmc.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Timer;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.input.Keyboard;

public class TimerModule extends Module {

    private final NumberSetting speed = new NumberSetting("Vitesse", 1.35D, 1.0D, 3.0D, 0.05D);

    public TimerModule() {
        super("Timer", "Accélère le jeu (ticks)", Category.MOVEMENT, Keyboard.KEY_NONE);
        addSetting(speed);
    }

    @Override
    protected void onEnable() {
        applySpeed();
    }

    @Override
    protected void onDisable() {
        setTimerSpeed(1.0F);
    }

    @Override
    public void onTick() {
        applySpeed();
    }

    private void applySpeed() {
        setTimerSpeed(speed.getValue().floatValue());
    }

    private void setTimerSpeed(float timerSpeed) {
        try {
            Timer timer = ReflectionHelper.getPrivateValue(
                    Minecraft.class, mc(), "timer", "field_71428_T"
            );
            ReflectionHelper.setPrivateValue(Timer.class, timer, timerSpeed, "timerSpeed", "field_74278_d");
        } catch (Exception ignored) {
        }
    }
}
