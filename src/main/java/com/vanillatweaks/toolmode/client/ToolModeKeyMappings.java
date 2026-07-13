package com.vanillatweaks.toolmode.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.vanillatweaks.VanillaTweaks;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid=VanillaTweaks.MOD_ID,value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public final class ToolModeKeyMappings {
    public static final KeyMapping TOGGLE=new KeyMapping("key.vanillatweaks.toggle_tool_mode", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,"key.categories.vanillatweaks");
    public static final KeyMapping CYCLE_AUTO_TOOL=new KeyMapping("key.vanillatweaks.cycle_auto_tool",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_B,"key.categories.vanillatweaks");
    public static final KeyMapping DISABLE_AUTO_TOOL=new KeyMapping("key.vanillatweaks.disable_auto_tool",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_LEFT_ALT,"key.categories.vanillatweaks");
    @SubscribeEvent public static void register(RegisterKeyMappingsEvent event){event.register(TOGGLE);event.register(CYCLE_AUTO_TOOL);event.register(DISABLE_AUTO_TOOL);}
    private ToolModeKeyMappings(){}
}
