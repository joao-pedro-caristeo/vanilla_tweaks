package com.vanillatweaks.toolmode.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.vanillatweaks.VanillaTweaks;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;

public final class ToolModeKeyMappings {
    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(VanillaTweaks.MOD_ID, "controls"));
    public static final KeyMapping TOGGLE=map("toggle_tool_mode",InputConstants.KEY_V);
    public static final KeyMapping CYCLE_AUTO_TOOL=map("cycle_auto_tool",InputConstants.KEY_B);
    public static final KeyMapping DISABLE_AUTO_TOOL=map("disable_auto_tool",InputConstants.KEY_LALT);
    private static KeyMapping map(String name,int code) {
        return new KeyMapping("key.vanillatweaks."+name,KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYBOARD.getOrCreate(code),CATEGORY,0);
    }
    public static void register(RegisterKeyMappingsEvent event){event.register(TOGGLE);event.register(CYCLE_AUTO_TOOL);event.register(DISABLE_AUTO_TOOL);}
    private ToolModeKeyMappings(){}
}
