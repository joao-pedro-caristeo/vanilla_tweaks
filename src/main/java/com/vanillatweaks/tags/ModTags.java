package com.vanillatweaks.tags;
import com.vanillatweaks.VanillaTweaks;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.damagesource.DamageType;
public final class ModTags {
    public static final TagKey<Block> HEAVY_MINING_BLOCKS = block("heavy_mining_blocks");
    public static final TagKey<Block> HASTE_INSTANT_MINE_BLOCKS = block("haste_instant_mine_blocks");
    public static final TagKey<Block> INSTANT_MINE_GLASS = block("instant_mine_glass");
    public static final TagKey<DamageType> PHYSICAL_DAMAGE_SOURCES = damage("physical_damage_sources");
    public static final TagKey<DamageType> EXPLOSION_DAMAGE_SOURCES = damage("explosion_damage_sources");
    private static TagKey<Block> block(String p) { return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(VanillaTweaks.MOD_ID,p)); }
    private static TagKey<DamageType> damage(String p) { return TagKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(VanillaTweaks.MOD_ID,p)); }
    private ModTags() {}
}
