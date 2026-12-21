package com.vanillatweaks.toolmode;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.ResourceLocation;
import java.util.function.Supplier;
public final class ModDataComponents {
    private static DataComponentType<ToolMode> TYPE;
    public static final Supplier<DataComponentType<ToolMode>> TOOL_MODE=()->TYPE;
    public static void register(){
        TYPE=Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, ResourceLocation.fromNamespaceAndPath("vanillatweaks","tool_enchantment_mode"),DataComponentType.<ToolMode>builder().persistent(ToolMode.CODEC).networkSynchronized(ToolMode.STREAM_CODEC).cacheEncoding().build());
    }
}