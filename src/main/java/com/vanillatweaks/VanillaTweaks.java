package com.vanillatweaks;
import com.vanillatweaks.config.ServerConfig;
import com.vanillatweaks.config.ClientConfig;
import com.vanillatweaks.config.StartupConfig;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import com.vanillatweaks.beacon.DirectionalBeaconNetworking;
import com.vanillatweaks.toolmode.ModDataComponents;
import com.vanillatweaks.spawner.SpawnerTweakAttachments;
import com.vanillatweaks.tool.NetheriteMiningSpeed;
@Mod(VanillaTweaks.MOD_ID)
public final class VanillaTweaks {
    public static final String MOD_ID = "vanillatweaks";
    public VanillaTweaks(IEventBus bus, ModContainer container) {
        ModDataComponents.REGISTER.register(bus);
        container.registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);
        container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        container.registerConfig(ModConfig.Type.STARTUP, StartupConfig.SPEC);
        bus.addListener(DirectionalBeaconNetworking::register);
        SpawnerTweakAttachments.register(bus);
        bus.addListener(NetheriteMiningSpeed::apply);
    }
}
