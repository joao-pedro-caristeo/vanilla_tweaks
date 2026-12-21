package com.vanillatweaks;
import com.vanillatweaks.config.*;
import com.vanillatweaks.fabric.FabricLifecycle;
import com.vanillatweaks.beacon.DirectionalBeaconNetworking;
import com.vanillatweaks.tool.NetheriteMiningSpeed;
import com.vanillatweaks.toolmode.ModDataComponents;
import com.vanillatweaks.spawner.SpawnerTweakAttachments;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
public final class VanillaTweaks implements ModInitializer {
    public static final String MOD_ID = "vanillatweaks";
    public void onInitialize() {
        var dir=FabricLoader.getInstance().getConfigDir();
        StartupConfig.SPEC.load(dir.resolve("vanillatweaks-startup.properties"));
        ServerConfig.SPEC.load(dir.resolve("vanillatweaks-server.properties"));
        ModDataComponents.register();
        SpawnerTweakAttachments.register();
        DirectionalBeaconNetworking.register();
        DefaultItemComponentEvents.MODIFY.register(NetheriteMiningSpeed::apply);
        net.fabricmc.fabric.api.item.v1.EnchantmentEvents.ALLOW_ENCHANTING.register((enchantment,stack,context) -> {
            if (!ServerConfig.UNIFIED_ENCHANTMENTS.get() || context != net.fabricmc.fabric.api.item.v1.EnchantingContext.ACCEPTABLE)
                return net.fabricmc.fabric.api.util.TriState.DEFAULT;
            return net.fabricmc.fabric.api.util.TriState.of(com.vanillatweaks.enchantment.EnchantmentCompatibilityRegistry.isEnchantmentValidForItem(stack,enchantment));
        });
        FabricLifecycle.register();
    }
}