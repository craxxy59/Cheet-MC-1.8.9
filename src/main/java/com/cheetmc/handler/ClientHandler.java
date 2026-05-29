package com.cheetmc.handler;

import com.cheetmc.module.ModuleManager;
import com.cheetmc.ui.ClickGUI;
import com.cheetmc.util.Mc;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

public class ClientHandler {

    private static final int GUI_KEY = Keyboard.KEY_RSHIFT;
    private static final int PANIC_KEY = Keyboard.KEY_P;

    private final ModuleManager moduleManager;
    private final ClickGUI clickGUI;

    public ClientHandler(ModuleManager moduleManager, ClickGUI clickGUI) {
        this.moduleManager = moduleManager;
        this.clickGUI = clickGUI;
    }

    private Minecraft mc() {
        return Mc.get();
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || mc().thePlayer == null || mc().theWorld == null) {
            return;
        }
        moduleManager.onTick();
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {
        if (mc().thePlayer == null || mc().theWorld == null) {
            return;
        }
        moduleManager.onRender3D(event.partialTicks);
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL || mc().thePlayer == null) {
            return;
        }
        moduleManager.onRender2D();
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (!Keyboard.getEventKeyState()) {
            return;
        }
        int key = Keyboard.getEventKey();

        if (key == PANIC_KEY) {
            moduleManager.panic();
            if (mc().currentScreen != null) {
                mc().displayGuiScreen(null);
            }
            return;
        }

        if (key == GUI_KEY) {
            mc().displayGuiScreen(clickGUI);
            return;
        }

        if (mc().currentScreen != null) {
            return;
        }

        moduleManager.onKey(key);
    }
}
