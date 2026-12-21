package com.vanillatweaks;
import com.vanillatweaks.config.*;
import com.vanillatweaks.legacy.Network;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
@Mod(VanillaTweaks.MOD_ID)
public final class VanillaTweaks {
    public static final String MOD_ID="vanillatweaks";
    public VanillaTweaks(){
        var cfg=FMLPaths.CONFIGDIR.get();
        StartupConfig.SPEC.load(cfg.resolve("vanillatweaks-startup.properties"));
        ServerConfig.SPEC.load(cfg.resolve("vanillatweaks-server.properties"));
        ClientConfig.SPEC.load(cfg.resolve("vanillatweaks-client.properties"));
        Network.register();
    }
}
