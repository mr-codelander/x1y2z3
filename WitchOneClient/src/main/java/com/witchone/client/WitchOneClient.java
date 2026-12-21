package com.witchone.client;

import com.witchone.client.config.ClientConfig;
import com.witchone.client.event.ClientEvents;
import com.witchone.client.gui.GuiController;
import com.witchone.client.module.ModuleManager;
import com.witchone.client.util.KeyBindings;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

import java.io.File;

@Mod(
    modid = WitchOneClient.MOD_ID,
    name = WitchOneClient.NAME,
    version = WitchOneClient.VERSION,
    acceptedMinecraftVersions = "[1.8.9]",
    clientSideOnly = true
)
public final class WitchOneClient {
    public static final String MOD_ID = "witchone";
    public static final String NAME = "WitchOne Client";
    public static final String VERSION = "0.1.0";

    @Mod.Instance(MOD_ID)
    public static WitchOneClient INSTANCE;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        File configDirectory = new File(event.getModConfigurationDirectory(), "witchone");
        if (!configDirectory.exists()) {
            configDirectory.mkdirs();
        }

        ModuleManager.registerDefaults();
        ClientConfig.load(new File(configDirectory, "client.properties"));
        KeyBindings.register();

        ClientEvents clientEvents = new ClientEvents();
        MinecraftForge.EVENT_BUS.register(clientEvents);
        FMLCommonHandler.instance().bus().register(clientEvents);
        MinecraftForge.EVENT_BUS.register(new GuiController());
    }
}
