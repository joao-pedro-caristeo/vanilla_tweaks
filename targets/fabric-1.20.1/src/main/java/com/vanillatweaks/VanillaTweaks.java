package com.vanillatweaks;
import com.vanillatweaks.config.*;
import com.vanillatweaks.legacy.Network;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
public final class VanillaTweaks implements ModInitializer {
    public static final String MOD_ID="vanillatweaks";
    public void onInitialize(){
        var cfg=FabricLoader.getInstance().getConfigDir();
        StartupConfig.SPEC.load(cfg.resolve("vanillatweaks-startup.properties"));
        ServerConfig.SPEC.load(cfg.resolve("vanillatweaks-server.properties"));
        ClientConfig.SPEC.load(cfg.resolve("vanillatweaks-client.properties"));
        Network.register();
        FabricEvents.register();
    }
}
