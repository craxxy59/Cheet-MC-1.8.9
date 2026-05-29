package com.cheetmc.client;

import com.cheetmc.handler.ClientHandler;
import com.cheetmc.module.ModuleManager;
import com.cheetmc.ui.ClickGUI;
import com.cheetmc.util.Mc;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;

public enum CheetClient {

    INSTANCE;

    private final ModuleManager moduleManager = new ModuleManager();
    private ClickGUI clickGUI;

    private boolean initialized;

    public void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        moduleManager.registerDefaults();
        clickGUI = new ClickGUI(moduleManager);
        MinecraftForge.EVENT_BUS.register(new ClientHandler(moduleManager, clickGUI));
    }

    public Minecraft getMc() {
        return Mc.get();
    }

    public ModuleManager getModuleManager() {
        return moduleManager;
    }

    public ClickGUI getClickGUI() {
        return clickGUI;
    }
}
