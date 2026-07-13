package com.vanillatweaks.tags;
import com.vanillatweaks.VanillaTweaks;import net.minecraft.core.registries.Registries;import net.minecraft.resources.ResourceLocation;import net.minecraft.tags.TagKey;import net.minecraft.world.item.Item;
public final class EnchantmentTags{
 public static final TagKey<Item> INFINITY_SUPPORTED_AMMO=item("infinity_supported_ammo"),INFINITY_EXCLUDED_AMMO=item("infinity_excluded_ammo");
 private static TagKey<Item>item(String path){return TagKey.create(Registries.ITEM,ResourceLocation.fromNamespaceAndPath(VanillaTweaks.MOD_ID,path));}private EnchantmentTags(){}
}
