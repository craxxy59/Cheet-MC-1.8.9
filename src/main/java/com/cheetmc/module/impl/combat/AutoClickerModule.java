package com.cheetmc.module.impl.combat;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import com.cheetmc.setting.NumberSetting;
import com.cheetmc.util.Timer;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.lang.reflect.Method;

public class AutoClickerModule extends Module {

    private final NumberSetting cps = new NumberSetting("CPS", 10.0D, 1.0D, 20.0D, 1.0D);

    private final Timer clickTimer = new Timer();

    public AutoClickerModule() {
        super("AutoClicker", "Clic gauche automatique", Category.COMBAT, Keyboard.KEY_NONE);
        addSetting(cps);
    }

    @Override
    public void onTick() {
        if (!Mouse.isButtonDown(0) || mc().currentScreen != null) {
            return;
        }
        long delay = (long) (1000.0D / Math.max(1.0D, cps.getValue()));
        if (clickTimer.hasElapsed(delay)) {
            invokeClickMouse();
            clickTimer.reset();
        }
    }

    private void invokeClickMouse() {
        try {
            Method clickMouse = ReflectionHelper.findMethod(
                    Minecraft.class,
                    mc(),
                    new String[]{"clickMouse", "func_147116_af"},
                    new Class[0]
            );
            clickMouse.invoke(mc());
        } catch (Exception e) {
            mc().thePlayer.swingItem();
        }
    }
}
