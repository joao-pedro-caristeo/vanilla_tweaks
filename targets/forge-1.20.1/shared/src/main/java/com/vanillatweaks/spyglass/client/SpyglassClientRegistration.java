package com.vanillatweaks.spyglass.client;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;
public final class SpyglassClientRegistration {
 public static final KeyMapping QUICK_SPYGLASS=new KeyMapping("key.vanillatweaks.quick_spyglass",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_C,"key.categories.vanillatweaks");
}
