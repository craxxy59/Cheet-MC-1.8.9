package com.cheetmc.module.impl.combat;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import com.cheetmc.setting.NumberSetting;
import com.cheetmc.util.ReachUtil;
import org.lwjgl.input.Keyboard;

public class ReachModule extends Module {

    private final NumberSetting distance = new NumberSetting("Distance", 4.5D, 3.0D, 6.0D, 0.1D);

    public ReachModule() {
        super("Reach", "Portée d'attaque / visée augmentée", Category.COMBAT, Keyboard.KEY_NONE);
        addSetting(distance);
    }

    public double getDistance() {
        return distance.getValue();
    }

    @Override
    public void onTick() {
        ReachUtil.updateEntityReach(distance.getValue());
    }
}
