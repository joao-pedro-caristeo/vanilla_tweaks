package com.vanillatweaks.toolmode.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.vanillatweaks.VanillaTweaks;
import net.minecraft.client.KeyMapping;
import com.vanillatweaks.fabric.Events.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

public final class ToolModeKeyMappings {
    public static final KeyMapping TOGGLE=new KeyMapping("key.vanillatweaks.toggle_tool_mode", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,"key.categories.vanillatweaks");
    public static final KeyMapping CYCLE_AUTO_TOOL=new KeyMapping("key.vanillatweaks.cycle_auto_tool",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_B,"key.categories.vanillatweaks");
    public static final KeyMapping DISABLE_AUTO_TOOL=new KeyMapping("key.vanillatweaks.disable_auto_tool",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_LEFT_ALT,"key.categories.vanillatweaks");
    public static void register(RegisterKeyMappingsEvent event){event.register(TOGGLE);event.register(CYCLE_AUTO_TOOL);event.register(DISABLE_AUTO_TOOL);}
    private ToolModeKeyMappings(){}
}
