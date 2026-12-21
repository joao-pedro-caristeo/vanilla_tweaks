package com.vanillatweaks.toolmode;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.spawner.SpawnerTweakData;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.registries.DeferredRegister;
import java.util.function.Supplier;

public final class ModDataComponents {
    public static final DeferredRegister<DataComponentType<?>> REGISTER =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, VanillaTweaks.MOD_ID);
    public static final Supplier<DataComponentType<ToolMode>> TOOL_MODE = REGISTER.register(
            "tool_enchantment_mode", () -> DataComponentType.<ToolMode>builder().persistent(ToolMode.CODEC).networkSynchronized(ToolMode.STREAM_CODEC).cacheEncoding().build());
    public static final Supplier<DataComponentType<SpawnerTweakData>> SPAWNER_TWEAKS = REGISTER.register(
            "spawner_tweaks", () -> DataComponentType.<SpawnerTweakData>builder().persistent(SpawnerTweakData.CODEC).cacheEncoding().build());
    private ModDataComponents() {}
}
