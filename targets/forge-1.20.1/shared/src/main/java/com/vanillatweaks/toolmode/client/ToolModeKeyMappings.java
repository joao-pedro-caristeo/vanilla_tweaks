package com.vanillatweaks.toolmode.client;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;
public final class ToolModeKeyMappings {
 public static final KeyMapping TOGGLE=new KeyMapping("key.vanillatweaks.toggle_tool_mode",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_V,"key.categories.vanillatweaks");
 public static final KeyMapping CYCLE_AUTO_TOOL=new KeyMapping("key.vanillatweaks.cycle_auto_tool",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_B,"key.categories.vanillatweaks");
 public static final KeyMapping DISABLE_AUTO_TOOL=new KeyMapping("key.vanillatweaks.disable_auto_tool",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_LEFT_ALT,"key.categories.vanillatweaks");
}
