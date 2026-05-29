package com.cheetmc.util;

import net.minecraft.client.Minecraft;

public final class Mc {

    private Mc() {
    }

    public static Minecraft get() {
        return Minecraft.getMinecraft();
    }
}
