package com.vanillatweaks;
import com.vanillatweaks.legacy.Events;
import com.vanillatweaks.trim.TrimTooltipHandler;
import com.vanillatweaks.toolmode.ToolModeTooltipHandler;
import com.vanillatweaks.toolmode.client.ToolModeKeyMappings;
import com.vanillatweaks.spyglass.client.SpyglassClientRegistration;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
@Mod.EventBusSubscriber(modid=VanillaTweaks.MOD_ID,value=Dist.CLIENT)
public final class ForgeClientEvents {
 @SubscribeEvent public static void tooltip(ItemTooltipEvent e){var event=new Events.ItemTooltipEvent(e.getEntity(),e.getItemStack(),e.getToolTip());TrimTooltipHandler.tooltip(event);ToolModeTooltipHandler.tooltip(event);}
 @Mod.EventBusSubscriber(modid=VanillaTweaks.MOD_ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
 public static final class Keys {
  @SubscribeEvent public static void register(RegisterKeyMappingsEvent e){e.register(SpyglassClientRegistration.QUICK_SPYGLASS);e.register(ToolModeKeyMappings.TOGGLE);e.register(ToolModeKeyMappings.CYCLE_AUTO_TOOL);e.register(ToolModeKeyMappings.DISABLE_AUTO_TOOL);}
 }
}
