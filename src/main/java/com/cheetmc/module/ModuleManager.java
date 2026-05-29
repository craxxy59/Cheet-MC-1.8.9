package com.cheetmc.module;

import com.cheetmc.module.impl.combat.AimAssistModule;
import com.cheetmc.module.impl.combat.AntiBotModule;
import com.cheetmc.module.impl.combat.AutoClickerModule;
import com.cheetmc.module.impl.combat.AutoPotModule;
import com.cheetmc.module.impl.combat.CriticalsModule;
import com.cheetmc.module.impl.combat.KillAuraModule;
import com.cheetmc.module.impl.combat.ReachModule;
import com.cheetmc.module.impl.combat.VelocityModule;
import com.cheetmc.module.impl.misc.AntiAfkModule;
import com.cheetmc.module.impl.misc.AutoRespawnModule;
import com.cheetmc.module.impl.misc.FastFallModule;
import com.cheetmc.module.impl.misc.FastUseModule;
import com.cheetmc.module.impl.misc.ToggleSneakModule;
import com.cheetmc.module.impl.movement.EagleModule;
import com.cheetmc.module.impl.movement.FastLadderModule;
import com.cheetmc.module.impl.movement.FlyModule;
import com.cheetmc.module.impl.movement.GlideModule;
import com.cheetmc.module.impl.movement.HighJumpModule;
import com.cheetmc.module.impl.movement.InvWalkModule;
import com.cheetmc.module.impl.movement.JesusModule;
import com.cheetmc.module.impl.movement.KeepSprintModule;
import com.cheetmc.module.impl.movement.NoFallModule;
import com.cheetmc.module.impl.movement.SafeWalkModule;
import com.cheetmc.module.impl.movement.SpeedModule;
import com.cheetmc.module.impl.movement.SpiderModule;
import com.cheetmc.module.impl.movement.SprintModule;
import com.cheetmc.module.impl.movement.StepModule;
import com.cheetmc.module.impl.movement.TimerModule;
import com.cheetmc.module.impl.player.AutoArmorModule;
import com.cheetmc.module.impl.player.AutoBlockModule;
import com.cheetmc.module.impl.player.AutoGapModule;
import com.cheetmc.module.impl.player.AntiFireModule;
import com.cheetmc.module.impl.player.AutoToolModule;
import com.cheetmc.module.impl.player.BlokEchellesModule;
import com.cheetmc.module.impl.player.ScaffoldModule;
import com.cheetmc.module.impl.player.FastBreakModule;
import com.cheetmc.module.impl.player.FastEatModule;
import com.cheetmc.module.impl.player.FastPlaceModule;
import com.cheetmc.module.impl.player.NoSlowModule;
import com.cheetmc.module.impl.render.AntiBlindModule;
import com.cheetmc.module.impl.render.ChestESPModule;
import com.cheetmc.module.impl.render.ESPModule;
import com.cheetmc.module.impl.render.FreecamModule;
import com.cheetmc.module.impl.render.FullbrightModule;
import com.cheetmc.module.impl.render.HudModule;
import com.cheetmc.module.impl.render.NametagsModule;
import com.cheetmc.module.impl.render.NoWeatherModule;
import com.cheetmc.module.impl.render.NoHurtCamModule;
import com.cheetmc.module.impl.render.OreESPModule;
import com.cheetmc.module.impl.render.TracersModule;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModuleManager {

    private final List<Module> modules = new ArrayList<Module>();

    public void registerDefaults() {
        // Combat
        register(new KillAuraModule());
        register(new AutoClickerModule());
        register(new VelocityModule());
        register(new CriticalsModule());
        register(new AimAssistModule());
        register(new ReachModule());
        register(new AutoPotModule());
        register(new AntiBotModule());
        // Mouvement
        register(new SprintModule());
        register(new FlyModule());
        register(new SpeedModule());
        register(new NoFallModule());
        register(new StepModule());
        register(new JesusModule());
        register(new SpiderModule());
        register(new SafeWalkModule());
        register(new TimerModule());
        register(new GlideModule());
        register(new FastLadderModule());
        register(new HighJumpModule());
        register(new KeepSprintModule());
        register(new InvWalkModule());
        register(new EagleModule());
        // Joueur
        register(new FastPlaceModule());
        register(new NoSlowModule());
        register(new FastBreakModule());
        register(new FastEatModule());
        register(new AutoToolModule());
        register(new AutoArmorModule());
        register(new AutoGapModule());
        register(new AntiFireModule());
        register(new ScaffoldModule());
        register(new BlokEchellesModule());
        register(new AutoBlockModule());
        // Render
        register(new FullbrightModule());
        register(new ESPModule());
        register(new TracersModule());
        register(new ChestESPModule());
        register(new NoHurtCamModule());
        register(new FreecamModule());
        register(new AntiBlindModule());
        register(new NoWeatherModule());
        register(new OreESPModule());
        register(new NametagsModule());
        register(new HudModule());
        // Divers
        register(new AutoRespawnModule());
        register(new AntiAfkModule());
        register(new FastUseModule());
        register(new ToggleSneakModule());
        register(new FastFallModule());
    }

    public void register(Module module) {
        modules.add(module);
    }

    public List<Module> getModules() {
        return Collections.unmodifiableList(modules);
    }

    public List<Module> getModulesByCategory(Category category) {
        List<Module> result = new ArrayList<Module>();
        for (Module module : modules) {
            if (module.getCategory() == category) {
                result.add(module);
            }
        }
        return result;
    }

    public Module getModuleByName(String name) {
        for (Module module : modules) {
            if (module.getName().equalsIgnoreCase(name)) {
                return module;
            }
        }
        return null;
    }

    public void onTick() {
        for (Module module : modules) {
            if (module.isEnabled()) {
                module.onTick();
            }
        }
    }

    public void onRender3D(float partialTicks) {
        for (Module module : modules) {
            if (module.isEnabled()) {
                module.onRender3D(partialTicks);
            }
        }
    }

    public void onRender2D() {
        for (Module module : modules) {
            if (module.isEnabled()) {
                module.onRender2D();
            }
        }
    }

    public void onKey(int key) {
        if (key == 0 || key == Keyboard.KEY_NONE) {
            return;
        }
        for (Module module : modules) {
            if (module.getKeyBind() == key) {
                module.toggle();
            }
        }
    }

    /** Désactive tous les modules (panic). */
    public void panic() {
        for (Module module : modules) {
            if (module.isEnabled()) {
                module.setEnabled(false);
            }
        }
    }
}
