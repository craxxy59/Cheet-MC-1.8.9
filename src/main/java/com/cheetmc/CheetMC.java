package com.cheetmc;

import com.cheetmc.client.CheetClient;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(
        modid = CheetMC.MOD_ID,
        name = CheetMC.MOD_NAME,
        version = CheetMC.VERSION,
        acceptedMinecraftVersions = "[1.8.9]"
)
public class CheetMC {

    public static final String MOD_ID = "cheetmc";
    public static final String MOD_NAME = "CheetMC";
    public static final String VERSION = "1.0.0";

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        CheetClient.INSTANCE.init();
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        // modules registered in CheetClient.init()
    }
}
