package com.vanillatweaks.trim;

import com.vanillatweaks.VanillaTweaks;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.minecraft.world.item.equipment.trim.TrimPatterns;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@EventBusSubscriber(modid = VanillaTweaks.MOD_ID)
public final class TrimEffectHandler {
    private static final String RAISER_NEXT = "vanillatweaks.raiser_next";
    private static final String WARD_LAST = "vanillatweaks.ward_last_grant";
    private record External(int amplifier, long expires, boolean ambient, boolean visible, boolean icon) {}
    private static final Map<UUID, Map<Holder<MobEffect>, External>> EXTERNAL = new HashMap<>();
    private static final Map<UUID, Set<Holder<MobEffect>>> OWNED = new HashMap<>();
    private static final ThreadLocal<Boolean> APPLYING = ThreadLocal.withInitial(() -> false);

    @SubscribeEvent
    public static void effectAdded(MobEffectEvent.Added event) {
        if (APPLYING.get() || !(event.getEntity() instanceof ServerPlayer player)) return;
        MobEffectInstance effect = event.getEffectInstance();
        long duration = effect.isInfiniteDuration() ? Long.MAX_VALUE : player.level().getGameTime() + effect.getDuration();
        EXTERNAL.computeIfAbsent(player.getUUID(), id -> new HashMap<>()).put(effect.getEffect(),
                new External(effect.getAmplifier(), duration, effect.isAmbient(), effect.isVisible(), effect.showIcon()));
    }

    @SubscribeEvent
    public static void equipmentChanged(LivingEquipmentChangeEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            TrimSynergyManager.invalidate(player);
            refresh(player);
        }
    }

    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e) { if (e.getEntity() instanceof ServerPlayer p) refresh(p); }
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e) { if (e.getEntity() instanceof ServerPlayer p) refresh(p); }
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e) { if (e.getEntity() instanceof ServerPlayer p) refresh(p); }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0) return;
        refresh(player);
        tickRaiser(player, TrimSynergyManager.get(player));
    }

    private static void refresh(ServerPlayer player) {
        TrimLoadout loadout = TrimSynergyManager.current(player);
        Map<Holder<MobEffect>, Integer> levels = new HashMap<>();
        addPattern(levels, loadout, TrimPatterns.SPIRE, MobEffects.STRENGTH, true);
        addPattern(levels, loadout, TrimPatterns.EYE, MobEffects.REGENERATION, true);
        addPattern(levels, loadout, TrimPatterns.SNOUT, MobEffects.FIRE_RESISTANCE, false);
        addPattern(levels, loadout, TrimPatterns.RIB, MobEffects.HASTE, true);
        addPattern(levels, loadout, TrimPatterns.VEX, MobEffects.INVISIBILITY, false);
        addPattern(levels, loadout, TrimPatterns.WARD, MobEffects.ABSORPTION, true);
        if (player.isInWaterOrRain()) addPattern(levels, loadout, TrimPatterns.TIDE, MobEffects.CONDUIT_POWER, false);
        addPattern(levels, loadout, TrimPatterns.WILD, MobEffects.HERO_OF_THE_VILLAGE, true);
        addPattern(levels, loadout, TrimPatterns.COAST, MobEffects.WATER_BREATHING, false);
        addPattern(levels, loadout, TrimPatterns.DUNE, MobEffects.SPEED, true);
        addPattern(levels, loadout, TrimPatterns.SENTRY, MobEffects.RESISTANCE, true);
        addPattern(levels, loadout, TrimPatterns.WAYFINDER, MobEffects.SLOW_FALLING, false);
        addPattern(levels, loadout, TrimPatterns.SHAPER, MobEffects.LUCK, true);
        addPattern(levels, loadout, TrimPatterns.SILENCE, MobEffects.HEALTH_BOOST, true);
        addPattern(levels, loadout, TrimPatterns.HOST, MobEffects.GLOWING, false);
        addPattern(levels, loadout, TrimPatterns.FLOW, MobEffects.JUMP_BOOST, true);
        if (player.isInWater()) addPattern(levels, loadout, TrimPatterns.BOLT, MobEffects.DOLPHINS_GRACE, false);
        if (TrimRules.material(TrimMaterials.REDSTONE)) {
            int tier = loadout.materialTier(TrimMaterials.REDSTONE);
            merge(levels, MobEffects.HASTE, tier, true);
        }
        Set<Holder<MobEffect>> owned = OWNED.computeIfAbsent(player.getUUID(), id -> new HashSet<>());
        for (Holder<MobEffect> old : Set.copyOf(owned)) if (!levels.containsKey(old)) {
            APPLYING.set(true);
            player.removeEffect(old);
            restoreExternal(player, old);
            APPLYING.set(false);
            owned.remove(old);
            if (old.equals(MobEffects.ABSORPTION)) player.getPersistentData().putLong(WARD_LAST, player.level().getGameTime());
        }
        levels.forEach((effect, level) -> apply(player, effect, level));
    }

    private static void addPattern(Map<Holder<MobEffect>, Integer> map, TrimLoadout loadout,
                                   net.minecraft.resources.ResourceKey<net.minecraft.world.item.equipment.trim.TrimPattern> pattern,
                                   Holder<MobEffect> effect, boolean scalable) {
        if (!TrimRules.pattern(pattern)) return;
        merge(map, effect, loadout.patternTier(pattern), scalable);
    }

    private static void merge(Map<Holder<MobEffect>, Integer> map, Holder<MobEffect> effect, int level, boolean scalable) {
        if (level <= 0) return;
        int supplied = scalable ? level : 1;
        Integer existing = map.get(effect);
        map.put(effect, existing != null && existing == supplied ? supplied + 1 : Math.max(existing == null ? 0 : existing, supplied));
    }

    private static void apply(ServerPlayer player, Holder<MobEffect> effect, int level) {
        MobEffectInstance active = player.getEffect(effect);
        Set<Holder<MobEffect>> owned = OWNED.computeIfAbsent(player.getUUID(), id -> new HashSet<>());
        if (active != null && !owned.contains(effect)) {
            long expires = active.isInfiniteDuration() ? Long.MAX_VALUE : player.level().getGameTime() + active.getDuration();
            EXTERNAL.computeIfAbsent(player.getUUID(), id -> new HashMap<>()).put(effect,
                    new External(active.getAmplifier(), expires, active.isAmbient(), active.isVisible(), active.showIcon()));
        }
        long lastWard = player.getPersistentData().getLongOr(WARD_LAST, 0L);
        if (effect.equals(MobEffects.ABSORPTION) && active == null && lastWard > 0
                && player.level().getGameTime() - lastWard < 1200) return;
        int effective = level;
        External saved = EXTERNAL.getOrDefault(player.getUUID(), Map.of()).get(effect);
        long remaining = saved == null ? 0 : saved.expires == Long.MAX_VALUE ? Integer.MAX_VALUE
                : Math.max(0, saved.expires - player.level().getGameTime());
        if (saved != null && remaining > 0) {
            int external = saved.amplifier + 1;
            effective = canStack(effect) && external == level ? level + 1 : Math.max(external, level);
        }
        int amplifier = Math.max(0, effective - 1);
        int duration = (int)Math.min(Integer.MAX_VALUE, Math.max(50, remaining));
        if (active == null || active.getAmplifier() != amplifier || active.getDuration() < 30) {
            APPLYING.set(true);
            player.addEffect(new MobEffectInstance(effect, duration, amplifier, true, false, true));
            APPLYING.set(false);
            owned.add(effect);
            if (effect.equals(MobEffects.ABSORPTION) && active == null)
                player.getPersistentData().putLong(WARD_LAST, player.level().getGameTime());
        }
    }

    private static boolean canStack(Holder<MobEffect> effect) {
        return !effect.equals(MobEffects.FIRE_RESISTANCE) && !effect.equals(MobEffects.WATER_BREATHING)
                && !effect.equals(MobEffects.INVISIBILITY) && !effect.equals(MobEffects.CONDUIT_POWER)
                && !effect.equals(MobEffects.GLOWING) && !effect.equals(MobEffects.SLOW_FALLING)
                && !effect.equals(MobEffects.DOLPHINS_GRACE);
    }

    private static void restoreExternal(ServerPlayer player, Holder<MobEffect> effect) {
        External saved = EXTERNAL.getOrDefault(player.getUUID(), Map.of()).get(effect);
        if (saved == null) return;
        long remaining = saved.expires == Long.MAX_VALUE ? Integer.MAX_VALUE : saved.expires - player.level().getGameTime();
        if (remaining > 0) player.addEffect(new MobEffectInstance(effect, (int)Math.min(Integer.MAX_VALUE, remaining),
                saved.amplifier, saved.ambient, saved.visible, saved.icon));
    }

    private static void tickRaiser(ServerPlayer player, TrimLoadout loadout) {
        if (!TrimRules.pattern(TrimPatterns.RAISER)) return;
        int tier = loadout.patternTier(TrimPatterns.RAISER);
        if (tier == 0) return;
        long now = player.level().getGameTime();
        var data = player.getPersistentData();
        long next = data.getLongOr(RAISER_NEXT, 0L);
        if (next == 0) { data.putLong(RAISER_NEXT, now + (tier == 2 ? 1200 : 2400)); return; }
        if (now >= next) {
            if (player.getFoodData().getFoodLevel() < 20)
                player.getFoodData().setFoodLevel(Math.min(20, player.getFoodData().getFoodLevel() + 2));
            data.putLong(RAISER_NEXT, now + (tier == 2 ? 1200 : 2400));
        }
    }
    private TrimEffectHandler() {}
}
