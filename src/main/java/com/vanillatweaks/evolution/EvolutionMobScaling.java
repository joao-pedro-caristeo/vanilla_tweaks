package com.vanillatweaks.evolution;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.config.ServerConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.Map;
import java.util.Queue;
import java.util.WeakHashMap;
import java.util.function.DoubleSupplier;

@EventBusSubscriber(modid = VanillaTweaks.MOD_ID)
public final class EvolutionMobScaling {
    private static final int UPDATE_BATCH_SIZE = 64;
    private static final int PERIODIC_REFRESH_TICKS = 1200;
    private static final Map<MinecraftServer, RefreshState> REFRESH = new WeakHashMap<>();
    private static final Map<MinecraftServer, Double> LAST_PROGRESSION = new WeakHashMap<>();
    private static final Map<MinecraftServer, Queue<Mob>> PENDING_NEW_MOBS = new WeakHashMap<>();

    private static final ScalingAttribute[] SCALING_ATTRIBUTES = {
            multiplied(Attributes.MAX_HEALTH, "max_health", () -> ServerConfig.EVOLUTION_MAX_HEALTH.get()),
            multiplied(Attributes.ATTACK_DAMAGE, "attack_damage", () -> ServerConfig.EVOLUTION_ATTACK_DAMAGE.get()),
            multiplied(Attributes.MOVEMENT_SPEED, "movement_speed", () -> ServerConfig.EVOLUTION_MOVEMENT_SPEED.get()),
            absolute(Attributes.KNOCKBACK_RESISTANCE, "knockback_resistance", () -> ServerConfig.EVOLUTION_KNOCKBACK_RESISTANCE.get()),
            multiplied(Attributes.FOLLOW_RANGE, "follow_range", () -> ServerConfig.EVOLUTION_FOLLOW_RANGE.get()),
            multiplied(Attributes.ARMOR, "armor", () -> ServerConfig.EVOLUTION_ARMOR.get()),
            absolute(Attributes.ATTACK_KNOCKBACK, "attack_knockback", () -> ServerConfig.EVOLUTION_ATTACK_KNOCKBACK.get())
    };

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide && event.getEntity() instanceof Mob mob
                && event.getLevel() instanceof ServerLevel level) {
            PENDING_NEW_MOBS.computeIfAbsent(level.getServer(), ignored -> new ArrayDeque<>()).add(mob);
        }
    }

    @SubscribeEvent
    public static void onTargetChange(LivingChangeTargetEvent event) {
        if (!ServerConfig.EVOLUTION_AGGRESSIVE_NEUTRALS.get() || !(event.getEntity() instanceof Mob mob)
                || !(mob.level() instanceof ServerLevel level)) return;
        apply(mob, level, event.getNewAboutToBeSetTarget() != null);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        Queue<Mob> pending = PENDING_NEW_MOBS.get(server);
        for (int processed = 0; pending != null && processed < UPDATE_BATCH_SIZE && !pending.isEmpty(); processed++) {
            Mob mob = pending.remove();
            if (mob.isAlive() && mob.level() instanceof ServerLevel level) apply(mob, level);
        }
        if (pending != null && pending.isEmpty()) PENDING_NEW_MOBS.remove(server);

        if (!ServerConfig.WORLD_EVOLUTION.get()) {
            if (server.getTickCount() % PERIODIC_REFRESH_TICKS == 0) requestRefresh(server);
        } else if (server.getTickCount() % 100 == 0) {
            double current = EvolutionProgression.snapshot(server).total();
            Double previous = LAST_PROGRESSION.put(server, current);
            if (previous == null || Math.abs(previous - current) > 0.0000001) requestRefresh(server);
            else if (server.getTickCount() % PERIODIC_REFRESH_TICKS == 0) requestRefresh(server);
        }

        RefreshState state = REFRESH.get(server);
        if (state == null) return;
        for (int processed = 0; processed < UPDATE_BATCH_SIZE;) {
            if (state.entities != null && state.entities.hasNext()) {
                Entity entity = state.entities.next();
                if (entity instanceof Mob mob && entity.level() instanceof ServerLevel level) apply(mob, level);
                processed++;
            } else if (state.levels.hasNext()) {
                state.entities = state.levels.next().getAllEntities().iterator();
            } else {
                REFRESH.remove(server);
                break;
            }
        }
    }

    public static void requestRefresh(MinecraftServer server) {
        REFRESH.put(server, new RefreshState(server.getAllLevels().iterator()));
    }

    public static void apply(Mob mob, ServerLevel level) {
        apply(mob, level, mob.getTarget() != null);
    }

    private static void apply(Mob mob, ServerLevel level, boolean aggressive) {
        float healthRatio = mob.getMaxHealth() <= 0.0F ? 1.0F : mob.getHealth() / mob.getMaxHealth();
        boolean eligible = ServerConfig.WORLD_EVOLUTION.get() && eligible(mob, aggressive);
        double progression = eligible ? EvolutionProgression.snapshot(level.getServer()).total() : 0.0;
        DifficultyInstance local = level.getCurrentDifficultyAt(mob.blockPosition());
        double localMultiplier = 1.0 + ServerConfig.EVOLUTION_LOCAL_DIFFICULTY.get() * local.getSpecialMultiplier();

        for (ScalingAttribute scaling : SCALING_ATTRIBUTES) {
            AttributeInstance attribute = mob.getAttribute(scaling.attribute);
            if (attribute == null) continue;
            double maximum = scaling.maximum.getAsDouble();
            double amount = Math.min(maximum, progression * maximum * localMultiplier);
            if (!eligible || amount <= 0.0) attribute.removeModifier(scaling.id);
            else attribute.addOrUpdateTransientModifier(new AttributeModifier(
                    scaling.id, amount, scaling.operation));
        }
        mob.setHealth(Math.min(mob.getMaxHealth(), Math.max(0.0F, healthRatio * mob.getMaxHealth())));
    }

    public static boolean eligible(Mob mob, boolean aggressive) {
        String entityId = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).toString();
        if (ServerConfig.EVOLUTION_EXCLUDED_ENTITIES.get().contains(entityId)) return false;
        boolean explicitlyIncluded = ServerConfig.EVOLUTION_INCLUDED_ENTITIES.get().contains(entityId);
        if ((mob instanceof EnderDragon || mob instanceof WitherBoss) && !ServerConfig.EVOLUTION_APPLY_BOSSES.get()) return false;
        if (mob instanceof TamableAnimal tamable && tamable.isTame() || mob instanceof AbstractGolem) return false;
        if (explicitlyIncluded) return true;
        if (mob instanceof NeutralMob || mob instanceof AbstractPiglin) {
            return ServerConfig.EVOLUTION_AGGRESSIVE_NEUTRALS.get() && aggressive;
        }
        if (mob.getType().getCategory() == MobCategory.MONSTER) return true;
        return ServerConfig.EVOLUTION_AGGRESSIVE_NEUTRALS.get() && aggressive;
    }

    public static Map<String, Double> calculatedBonuses(Mob mob, ServerLevel level) {
        double progression = EvolutionProgression.snapshot(level.getServer()).total();
        double localMultiplier = 1.0 + ServerConfig.EVOLUTION_LOCAL_DIFFICULTY.get()
                * level.getCurrentDifficultyAt(mob.blockPosition()).getSpecialMultiplier();
        Map<String, Double> result = new HashMap<>();
        for (ScalingAttribute scaling : SCALING_ATTRIBUTES) {
            if (mob.getAttribute(scaling.attribute) != null) {
                double maximum = scaling.maximum.getAsDouble();
                result.put(scaling.id.getPath(), Math.min(maximum, progression * maximum * localMultiplier));
            }
        }
        return result;
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(VanillaTweaks.MOD_ID, "world_evolution_" + path);
    }

    private static ScalingAttribute multiplied(Holder<Attribute> attribute, String path, DoubleSupplier maximum) {
        return new ScalingAttribute(attribute, id(path), maximum, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    private static ScalingAttribute absolute(Holder<Attribute> attribute, String path, DoubleSupplier maximum) {
        return new ScalingAttribute(attribute, id(path), maximum, AttributeModifier.Operation.ADD_VALUE);
    }

    private record ScalingAttribute(Holder<Attribute> attribute, ResourceLocation id, DoubleSupplier maximum,
                                    AttributeModifier.Operation operation) {}

    private static final class RefreshState {
        private final Iterator<ServerLevel> levels;
        private Iterator<Entity> entities;
        private RefreshState(Iterator<ServerLevel> levels) { this.levels = levels; }
    }

    private EvolutionMobScaling() {}
}
