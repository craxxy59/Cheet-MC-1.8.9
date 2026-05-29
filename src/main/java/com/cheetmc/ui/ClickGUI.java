package com.cheetmc.ui;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import com.cheetmc.module.ModuleManager;
import com.cheetmc.setting.BooleanSetting;
import com.cheetmc.setting.ModeSetting;
import com.cheetmc.setting.NumberSetting;
import com.cheetmc.setting.Setting;
import com.cheetmc.util.KeybindUtil;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ClickGUI extends GuiScreen {

    private static final int PANEL_WIDTH = 128;
    private static final int SETTINGS_WIDTH = 160;
    private static final int HEADER_HEIGHT = 16;
    private static final int MODULE_HEIGHT = 14;
    private static final int PANEL_GAP = 6;
    private static final int TAB_HEIGHT = 14;

    private enum Tab {
        MODULES("Modules"),
        KEYBINDS("Touches");

        private final String label;

        Tab(String label) {
            this.label = label;
        }
    }

    private final ModuleManager moduleManager;
    private final List<Panel> panels = new ArrayList<Panel>();
    private Tab currentTab = Tab.MODULES;
    private Module bindingModule;
    private Module settingsModule;
    private List<Module> keybindModules;

    public ClickGUI(ModuleManager moduleManager) {
        this.moduleManager = moduleManager;
        rebuildPanels();
        keybindModules = new ArrayList<Module>(moduleManager.getModules());
    }

    private void rebuildPanels() {
        panels.clear();
        int x = 8;
        for (Category category : Category.values()) {
            List<Module> modules = moduleManager.getModulesByCategory(category);
            if (modules.isEmpty()) {
                continue;
            }
            panels.add(new Panel(category, x, 36, modules));
            x += PANEL_WIDTH + PANEL_GAP;
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();

        ScaledResolution sr = new ScaledResolution(mc);
        String title;
        if (bindingModule != null) {
            title = "Touche pour: " + bindingModule.getName() + " (ESC = aucune)";
        } else if (settingsModule != null) {
            title = "Reglages: " + settingsModule.getName() + " — clic gauche + / droit -";
        } else {
            title = "CheetMC — Shift GUI | P Panic | clic milieu = reglages";
        }
        fontRendererObj.drawStringWithShadow(title, (sr.getScaledWidth() - fontRendererObj.getStringWidth(title)) / 2, 6, 0xFFFFFF);

        drawTabs(mouseX, mouseY, sr);

        if (currentTab == Tab.MODULES) {
            for (Panel panel : panels) {
                panel.drawModules(mouseX, mouseY);
            }
            if (settingsModule != null && settingsModule.hasSettings()) {
                drawSettingsPanel(mouseX, mouseY, sr);
            }
        } else {
            drawKeybindList(mouseX, mouseY, sr);
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawTabs(int mouseX, int mouseY, ScaledResolution sr) {
        int tabY = 18;
        int tabX = (sr.getScaledWidth() - 130) / 2;
        for (Tab tab : Tab.values()) {
            boolean active = tab == currentTab;
            boolean hover = mouseX >= tabX && mouseX <= tabX + 60
                    && mouseY >= tabY && mouseY <= tabY + TAB_HEIGHT;
            int color = active ? 0xCC2a4a7a : (hover ? 0xCC333355 : 0xCC1a1a2e);
            drawRect(tabX, tabY, tabX + 60, tabY + TAB_HEIGHT, color);
            int textColor = active ? 0xFFFFFF : 0xAAAAAA;
            fontRendererObj.drawStringWithShadow(tab.label, tabX + 8, tabY + 3, textColor);
            tabX += 65;
        }
    }

    private void drawSettingsPanel(int mouseX, int mouseY, ScaledResolution sr) {
        int panelX = sr.getScaledWidth() - SETTINGS_WIDTH - 10;
        int panelY = 36;
        List<Setting<?>> settings = settingsModule.getSettings();
        int height = HEADER_HEIGHT + settings.size() * MODULE_HEIGHT + 6;

        drawRect(panelX, panelY, panelX + SETTINGS_WIDTH, panelY + HEADER_HEIGHT, 0xCC1a1a2e);
        drawRect(panelX, panelY + HEADER_HEIGHT, panelX + SETTINGS_WIDTH, panelY + height, 0xCC12121f);
        fontRendererObj.drawStringWithShadow(settingsModule.getName(), panelX + 4, panelY + 4, 0xFFAA55);

        int rowY = panelY + HEADER_HEIGHT + 2;
        for (Setting<?> setting : settings) {
            boolean hover = mouseX >= panelX && mouseX <= panelX + SETTINGS_WIDTH
                    && mouseY >= rowY && mouseY <= rowY + MODULE_HEIGHT - 2;
            int color = hover ? 0xFFFFFF : 0xCCCCCC;
            String left = setting.getName();
            String right = setting.getDisplayValue();
            fontRendererObj.drawStringWithShadow(left, panelX + 4, rowY + 2, color);
            fontRendererObj.drawStringWithShadow(right, panelX + SETTINGS_WIDTH - fontRendererObj.getStringWidth(right) - 4, rowY + 2, 0x55FF55);
            rowY += MODULE_HEIGHT;
        }
    }

    private void drawKeybindList(int mouseX, int mouseY, ScaledResolution sr) {
        int listX = 20;
        int listY = 36;
        int listW = sr.getScaledWidth() - 40;
        int rowH = MODULE_HEIGHT;
        int totalH = keybindModules.size() * rowH + 8;

        drawRect(listX, listY, listX + listW, listY + totalH, 0xCC12121f);
        fontRendererObj.drawStringWithShadow("Clic = changer la touche", listX + 4, listY + 2, 0x55AAFF);

        int rowY = listY + 14;
        for (Module module : keybindModules) {
            boolean hover = mouseX >= listX && mouseX <= listX + listW
                    && mouseY >= rowY && mouseY <= rowY + rowH - 2;
            boolean binding = module == bindingModule;
            int nameColor = binding ? 0xFFFF55 : (module.isEnabled() ? 0x55FF55 : (hover ? 0xFFFFFF : 0xAAAAAA));
            String keyText = "[" + KeybindUtil.getDisplayName(module.getKeyBind()) + "]";
            fontRendererObj.drawStringWithShadow(module.getName(), listX + 6, rowY + 2, nameColor);
            fontRendererObj.drawStringWithShadow(keyText, listX + listW - fontRendererObj.getStringWidth(keyText) - 6, rowY + 2, 0xFFAA55);
            rowY += rowH;
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (handleTabClick(mouseX, mouseY)) {
            return;
        }

        if (currentTab == Tab.MODULES) {
            if (settingsModule != null && handleSettingsClick(mouseX, mouseY, mouseButton)) {
                return;
            }
            for (Panel panel : panels) {
                if (panel.mouseClickedModules(mouseX, mouseY, mouseButton)) {
                    return;
                }
            }
        } else if (currentTab == Tab.KEYBINDS && mouseButton == 0) {
            handleKeybindClick(mouseX, mouseY);
            return;
        }

        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    private boolean handleSettingsClick(int mouseX, int mouseY, int mouseButton) {
        ScaledResolution sr = new ScaledResolution(mc);
        int panelX = sr.getScaledWidth() - SETTINGS_WIDTH - 10;
        int panelY = 36;
        int rowY = panelY + HEADER_HEIGHT + 2;

        for (Setting<?> setting : settingsModule.getSettings()) {
            if (mouseX >= panelX && mouseX <= panelX + SETTINGS_WIDTH
                    && mouseY >= rowY && mouseY <= rowY + MODULE_HEIGHT - 2) {
                if (setting instanceof NumberSetting) {
                    ((NumberSetting) setting).increment(mouseButton == 0);
                } else if (setting instanceof BooleanSetting) {
                    ((BooleanSetting) setting).toggle();
                } else if (setting instanceof ModeSetting) {
                    ((ModeSetting) setting).cycle();
                }
                return true;
            }
            rowY += MODULE_HEIGHT;
        }
        return false;
    }

    private boolean handleTabClick(int mouseX, int mouseY) {
        ScaledResolution sr = new ScaledResolution(mc);
        int tabY = 18;
        int tabX = (sr.getScaledWidth() - 130) / 2;
        for (Tab tab : Tab.values()) {
            if (mouseX >= tabX && mouseX <= tabX + 60
                    && mouseY >= tabY && mouseY <= tabY + TAB_HEIGHT) {
                currentTab = tab;
                bindingModule = null;
                return true;
            }
            tabX += 65;
        }
        return false;
    }

    private void handleKeybindClick(int mouseX, int mouseY) {
        ScaledResolution sr = new ScaledResolution(mc);
        int listX = 20;
        int listY = 36;
        int listW = sr.getScaledWidth() - 40;
        int rowY = listY + 14;
        for (Module module : keybindModules) {
            if (mouseX >= listX && mouseX <= listX + listW
                    && mouseY >= rowY && mouseY <= rowY + MODULE_HEIGHT - 2) {
                bindingModule = module;
                return;
            }
            rowY += MODULE_HEIGHT;
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (bindingModule != null) {
            if (keyCode == Keyboard.KEY_ESCAPE) {
                bindingModule.setKeyBind(Keyboard.KEY_NONE);
            } else if (keyCode != Keyboard.KEY_RSHIFT && keyCode != Keyboard.KEY_P) {
                bindingModule.setKeyBind(keyCode);
            }
            bindingModule = null;
            return;
        }
        if (keyCode == Keyboard.KEY_ESCAPE) {
            if (settingsModule != null) {
                settingsModule = null;
                return;
            }
            mc.displayGuiScreen(null);
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    private class Panel {

        private final Category category;
        private final int x;
        private final int y;
        private final List<Module> modules;

        Panel(Category category, int x, int y, List<Module> modules) {
            this.category = category;
            this.x = x;
            this.y = y;
            this.modules = modules;
        }

        void drawModules(int mouseX, int mouseY) {
            int height = HEADER_HEIGHT + modules.size() * MODULE_HEIGHT + 4;
            drawRect(x, y, x + PANEL_WIDTH, y + HEADER_HEIGHT, 0xCC1a1a2e);
            drawRect(x, y + HEADER_HEIGHT, x + PANEL_WIDTH, y + height, 0xCC12121f);
            fontRendererObj.drawStringWithShadow(category.getDisplayName(), x + 4, y + 4, 0x55AAFF);

            int moduleY = y + HEADER_HEIGHT + 2;
            for (Module module : modules) {
                boolean hover = mouseX >= x && mouseX <= x + PANEL_WIDTH
                        && mouseY >= moduleY && mouseY <= moduleY + MODULE_HEIGHT - 2;
                boolean selected = module == settingsModule;
                int textColor = module.isEnabled() ? 0x55FF55 : (hover ? 0xFFFFFF : 0xAAAAAA);
                if (selected) {
                    textColor = 0xFFFF55;
                }
                fontRendererObj.drawStringWithShadow(module.getName(), x + 4, moduleY + 2, textColor);
                if (module.hasSettings()) {
                    fontRendererObj.drawStringWithShadow("*", x + PANEL_WIDTH - 8, moduleY + 2, 0xFFAA55);
                }
                String key = KeybindUtil.getDisplayName(module.getKeyBind());
                if (!key.equals("Aucune")) {
                    String shortKey = key.length() > 4 ? key.substring(0, 4) : key;
                    fontRendererObj.drawStringWithShadow(shortKey, x + PANEL_WIDTH - 20, moduleY + 2, 0x888888);
                }
                moduleY += MODULE_HEIGHT;
            }
        }

        boolean mouseClickedModules(int mouseX, int mouseY, int mouseButton) {
            int moduleY = y + HEADER_HEIGHT + 2;
            for (Module module : modules) {
                if (mouseX >= x && mouseX <= x + PANEL_WIDTH
                        && mouseY >= moduleY && mouseY <= moduleY + MODULE_HEIGHT - 2) {
                    if (mouseButton == 0) {
                        module.toggle();
                    } else if (mouseButton == 1) {
                        currentTab = Tab.KEYBINDS;
                        bindingModule = module;
                    } else if (mouseButton == 2 && module.hasSettings()) {
                        settingsModule = module;
                    }
                    return true;
                }
                moduleY += MODULE_HEIGHT;
            }
            return false;
        }
    }
}
