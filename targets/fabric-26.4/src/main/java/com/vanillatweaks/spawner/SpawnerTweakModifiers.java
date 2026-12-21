package com.vanillatweaks.spawner;

import com.vanillatweaks.VanillaTweaks;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Central, extensible registry of every Spawner Tweak modifier. Each entry is fully
 * self-contained (item, effect and feedback), so applying one is a single
 * lookup instead of a growing if/else or switch statement.
 */
public final class SpawnerTweakModifiers {
    public static final List<SpawnerTweakModifier> ALL = List.of(
            modifier("sugar", Items.SUGAR, SoundEvents.BEE_POLLINATE, ParticleTypes.CRIT,
                    (draft, count) -> draft.applySugar(count)),
            modifier("clock", Items.CLOCK, SoundEvents.BELL_BLOCK, ParticleTypes.ENCHANT,
                    (draft, count) -> draft.applyClock(count)),
            modifier("fermented_spider_eye", Items.FERMENTED_SPIDER_EYE, SoundEvents.WITCH_DRINK, ParticleTypes.WITCH,
                    (draft, count) -> draft.applySpawnCount(count)),
            modifier("ghast_tear", Items.GHAST_TEAR, SoundEvents.BEACON_POWER_SELECT, ParticleTypes.SOUL_FIRE_FLAME,
                    (draft, count) -> draft.applyNearbyLimit(count)),
            modifier("prismarine_crystals", Items.PRISMARINE_CRYSTALS, SoundEvents.CONDUIT_ACTIVATE, ParticleTypes.NAUTILUS,
                    (draft, count) -> draft.applyActivationRange(count)),
            modifier("blaze_powder", Items.BLAZE_POWDER, SoundEvents.BLAZE_SHOOT.value(), ParticleTypes.FLAME,
                    (draft, count) -> draft.applySpawnRange(count)),
            modifier("nether_star", Items.NETHER_STAR, SoundEvents.BEACON_ACTIVATE, ParticleTypes.TOTEM_OF_UNDYING,
                    (draft, count) -> draft.applyNetherStar()),
            modifier("wool", Items.WOOL.pick(net.minecraft.world.item.DyeColor.WHITE), SoundEvents.WOOL.placeSound().orElseThrow().value(), ParticleTypes.POOF,
                    (draft, count) -> draft.applyWool(count)),
            modifier("emerald_block", Items.EMERALD_BLOCK, SoundEvents.VILLAGER_YES, ParticleTypes.HAPPY_VILLAGER,
                    (draft, count) -> draft.applyEmeraldDrops(count)),
            modifier("lapis_block", Items.LAPIS_BLOCK, SoundEvents.EXPERIENCE_ORB_PICKUP, ParticleTypes.ENCHANT,
                    (draft, count) -> draft.applyLapisXp(count)),
            modifier("amethyst_shard", Items.AMETHYST_SHARD, SoundEvents.AMETHYST_BLOCK_CHIME, ParticleTypes.ENCHANT,
                    (draft, count) -> draft.applyAmethystEquipment(count)),
            modifier("pointed_dripstone", Items.POINTED_DRIPSTONE, SoundEvents.POINTED_DRIPSTONE_LAND, ParticleTypes.DRIPPING_DRIPSTONE_WATER,
                    (draft, count) -> draft.applyDripstoneHealth(count)),
            modifier("soul_lantern", Items.SOUL_LANTERN, SoundEvents.SOUL_ESCAPE.value(), ParticleTypes.SOUL,
                    (draft, count) -> draft.applyLightTolerance(count)),
            modifier("dragon_breath", Items.DRAGON_BREATH, SoundEvents.BREWING_STAND_BREW, net.minecraft.core.particles.PowerParticleOption.create(ParticleTypes.DRAGON_BREATH,1.0F),
                    (draft, count) -> draft.applyDragonBreathVariant(count))
    );

    /** Every wool color triggers the same "wool" modifier. */
    private static final List<Item> WOOL_ITEMS = List.of(
            Items.WOOL.pick(net.minecraft.world.item.DyeColor.WHITE), Items.WOOL.pick(net.minecraft.world.item.DyeColor.ORANGE), Items.WOOL.pick(net.minecraft.world.item.DyeColor.MAGENTA), Items.WOOL.pick(net.minecraft.world.item.DyeColor.LIGHT_BLUE), Items.WOOL.pick(net.minecraft.world.item.DyeColor.YELLOW),
            Items.WOOL.pick(net.minecraft.world.item.DyeColor.LIME), Items.WOOL.pick(net.minecraft.world.item.DyeColor.PINK), Items.WOOL.pick(net.minecraft.world.item.DyeColor.GRAY), Items.WOOL.pick(net.minecraft.world.item.DyeColor.LIGHT_GRAY), Items.WOOL.pick(net.minecraft.world.item.DyeColor.CYAN),
            Items.WOOL.pick(net.minecraft.world.item.DyeColor.PURPLE), Items.WOOL.pick(net.minecraft.world.item.DyeColor.BLUE), Items.WOOL.pick(net.minecraft.world.item.DyeColor.BROWN), Items.WOOL.pick(net.minecraft.world.item.DyeColor.GREEN), Items.WOOL.pick(net.minecraft.world.item.DyeColor.RED), Items.WOOL.pick(net.minecraft.world.item.DyeColor.BLACK)
    );

    public static final Map<Item, SpawnerTweakModifier> BY_ITEM = buildIndex();

    private static Map<Item, SpawnerTweakModifier> buildIndex() {
        Map<Item, SpawnerTweakModifier> map = new LinkedHashMap<>();
        for (SpawnerTweakModifier modifier : ALL) {
            map.put(modifier.item(), modifier);
        }
        SpawnerTweakModifier woolModifier = map.get(Items.WOOL.pick(net.minecraft.world.item.DyeColor.WHITE));
        for (Item woolItem : WOOL_ITEMS) {
            map.put(woolItem, woolModifier);
        }
        return map;
    }

    private static SpawnerTweakModifier modifier(String path, Item item,
            net.minecraft.sounds.SoundEvent sound, net.minecraft.core.particles.ParticleOptions particle,
            java.util.function.BiConsumer<SpawnerStatDraft, Integer> effect) {
        return new SpawnerTweakModifier(Identifier.fromNamespaceAndPath(VanillaTweaks.MOD_ID, path), item, sound, particle, effect);
    }

    private SpawnerTweakModifiers() {}
}
