package com.cheetmc.module.impl.render;

import com.cheetmc.client.CheetClient;
import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class HudModule extends Module {

    public HudModule() {
        super("HUD", "Liste des modules actifs à l'écran", Category.RENDER, Keyboard.KEY_NONE);
        setEnabled(true);
    }

    @Override
    public void onRender2D() {
        List<Module> enabled = new ArrayList<Module>();
        for (Module module : CheetClient.INSTANCE.getModuleManager().getModules()) {
            if (module.isEnabled() && module != this) {
                enabled.add(module);
            }
        }
        Collections.sort(enabled, new Comparator<Module>() {
            @Override
            public int compare(Module a, Module b) {
                return Integer.compare(
                        mc().fontRendererObj.getStringWidth(b.getName()),
                        mc().fontRendererObj.getStringWidth(a.getName())
                );
            }
        });

        ScaledResolution sr = new ScaledResolution(mc());
        int y = 2;
        for (Module module : enabled) {
            String text = module.getName();
            int width = mc().fontRendererObj.getStringWidth(text);
            mc().fontRendererObj.drawStringWithShadow(
                    text,
                    sr.getScaledWidth() - width - 4,
                    y,
                    0x55FF55
            );
            y += mc().fontRendererObj.FONT_HEIGHT + 2;
        }
    }
}
