package com.vanillatweaks;

import com.vanillatweaks.config.ServerConfig;
import com.vanillatweaks.config.ClientConfig;
import com.vanillatweaks.config.StartupConfig;
import com.vanillatweaks.beacon.DirectionalBeaconNetworking;
import com.vanillatweaks.toolmode.ModDataComponents;
import com.vanillatweaks.tool.NetheriteMiningSpeed;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(VanillaTweaks.MOD_ID)
public final class VanillaTweaks {
    public static final String MOD_ID = "vanillatweaks";
    public VanillaTweaks(FMLJavaModLoadingContext context) {
        ModDataComponents.REGISTER.register(context.getModBusGroup());
        context.registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);
        context.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        context.registerConfig(ModConfig.Type.COMMON, StartupConfig.SPEC);
        DirectionalBeaconNetworking.register();
        NetheriteMiningSpeed.register();
        ForgeEvents.register();
        if (FMLEnvironment.dist == Dist.CLIENT) ForgeClientEvents.register();
    }
}
