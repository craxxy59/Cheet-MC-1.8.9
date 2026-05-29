package com.cheetmc.module.impl.combat;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import org.lwjgl.input.Keyboard;

/**
 * Marqueur : les autres modules peuvent ignorer les entités sans vie max normale.
 * Filtre appliqué via EntityUtil quand ce module est actif.
 */
public class AntiBotModule extends Module {

    public AntiBotModule() {
        super("AntiBot", "Ignore les faux joueurs (bots)", Category.COMBAT, Keyboard.KEY_NONE);
    }

    public static boolean isEnabledGlobally() {
        return INSTANCE != null && INSTANCE.isEnabled();
    }

    private static AntiBotModule INSTANCE;

    @Override
    protected void onEnable() {
        INSTANCE = this;
    }

    @Override
    protected void onDisable() {
        if (INSTANCE == this) {
            INSTANCE = null;
        }
    }
}
