package com.vanillatweaks.evolution;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;


import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.config.ServerConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;



import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = VanillaTweaks.MOD_ID)
public final class EvolutionRareEvents {
    private static final int PROCESS_PER_TICK = 64;
    private static final String PROCESSED = "vanillatweaks_world_evolution_rare_processed";
    private static final Identifier ZOMBIE_LEADER_BONUS = Identifier.withDefaultNamespace("leader_zombie_bonus");
    private static final Map<MinecraftServer, Queue<Entity>> PENDING = new WeakHashMap<>();
    private static final List<Holder<MobEffect>> SPIDER_EFFECTS = List.of(
            MobEffects.SPEED, MobEffects.STRENGTH, MobEffects.REGENERATION
    );
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD
    };
    private static final Item[][] ARMOR_TIERS = {
            {Items.LEATHER_BOOTS, Items.LEATHER_LEGGINGS, Items.LEATHER_CHESTPLATE, Items.LEATHER_HELMET},
            {Items.GOLDEN_BOOTS, Items.GOLDEN_LEGGINGS, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_HELMET},
            {Items.CHAINMAIL_BOOTS, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_HELMET},
            {Items.IRON_BOOTS, Items.IRON_LEGGINGS, Items.IRON_CHESTPLATE, Items.IRON_HELMET},
            {Items.DIAMOND_BOOTS, Items.DIAMOND_LEGGINGS, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_HELMET}
    };

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (!ServerConfig.WORLD_EVOLUTION.get() || event.getLevel().isClientSide() || event.loadedFromDisk()
                || !(event.getLevel() instanceof ServerLevel level)) return;

        if (!ServerConfig.EVOLUTION_RARE_EVENTS.get()) {
            if (event.getEntity() instanceof Zombie) enqueue(level, event.getEntity());
            return;
        }

        if (event.getEntity() instanceof LightningBolt) {
            enqueue(level, event.getEntity());
            return;
        }
        if (!(event.getEntity() instanceof Mob mob) || mob.getPersistentData().getBooleanOr(PROCESSED, false)) return;
        mob.getPersistentData().putBoolean(PROCESSED, true);
        enqueue(level, mob);
    }

    @SubscribeEvent
    public static void afterServerTick(ServerTickEvent.Post event) {
        Queue<Entity> queue = PENDING.get(event.getServer());
        if (queue == null) return;
        for (int processed = 0; processed < PROCESS_PER_TICK && !queue.isEmpty(); processed++) {
            Entity entity = queue.remove();
            if (!entity.isAlive() || !(entity.level() instanceof ServerLevel level)) continue;
            if (entity instanceof LightningBolt lightning) trySkeletonTrap(lightning, level);
            else if (entity instanceof Mob mob) processMob(mob, level);
        }
        if (queue.isEmpty()) PENDING.remove(event.getServer());
    }

    private static void enqueue(ServerLevel level, Entity entity) {
        PENDING.computeIfAbsent(level.getServer(), ignored -> new ArrayDeque<>()).add(entity);
    }

    private static void processMob(Mob mob, ServerLevel level) {
        if (!EvolutionMobScaling.eligible(mob, mob.getTarget() != null)) return;

        double progression = EvolutionProgression.snapshot(level.getServer()).total();
        DifficultyInstance difficulty = level.getCurrentDifficultyAt(mob.blockPosition());
        RandomSource random = mob.getRandom();
        boolean rareEvents = ServerConfig.EVOLUTION_RARE_EVENTS.get();
        if (mob instanceof Zombie zombie) improveZombieLeader(zombie, rareEvents ? progression : 0.0, difficulty, random);
        if (!rareEvents || progression <= 0.0) return;

        if (mob instanceof Spider spider) {
            if (!spider.isVehicle() && random.nextDouble() < chance(ServerConfig.EVOLUTION_SPIDER_JOCKEY.get(), progression, difficulty)) {
                addSpiderJockey(spider, level, difficulty);
            }
            addSpiderEffect(spider, progression, difficulty, random);
        }
        if (mob instanceof Zombie zombie && zombie.isBaby() && !zombie.isPassenger()
                && random.nextDouble() < chance(ServerConfig.EVOLUTION_CHICKEN_JOCKEY.get(), progression, difficulty)) {
            addChickenJockey(zombie, level, difficulty);
        }
        if (mob instanceof WitherSkeleton witherSkeleton) {
            improveWitherSkeletonWeapon(witherSkeleton, level, progression, difficulty, random);
        }
        if (mob instanceof Zombie || mob instanceof Skeleton) {
            improveEquipment(mob, level, progression, difficulty, random);
        }
    }

    private static void addSpiderJockey(Spider spider, ServerLevel level, DifficultyInstance difficulty) {
        Skeleton skeleton = EntityTypes.SKELETON.create(level, EntitySpawnReason.JOCKEY);
        if (skeleton == null) return;
        skeleton.snapTo(spider.getX(), spider.getY(), spider.getZ(), spider.getYRot(), 0.0F);
        skeleton.finalizeSpawn(level, difficulty, EntitySpawnReason.JOCKEY, null);
        skeleton.startRiding(spider);
        level.addFreshEntity(skeleton);
    }

    private static void addChickenJockey(Zombie zombie, ServerLevel level, DifficultyInstance difficulty) {
        Chicken chicken = EntityTypes.CHICKEN.create(level, EntitySpawnReason.JOCKEY);
        if (chicken == null) return;
        chicken.snapTo(zombie.getX(), zombie.getY(), zombie.getZ(), zombie.getYRot(), 0.0F);
        chicken.finalizeSpawn(level, difficulty, EntitySpawnReason.JOCKEY, null);
        chicken.setChickenJockey(true);
        zombie.startRiding(chicken);
        level.addFreshEntity(chicken);
    }

    private static void addSpiderEffect(Spider spider, double progression, DifficultyInstance difficulty, RandomSource random) {
        if (spider.hasEffect(MobEffects.INVISIBILITY)) return;
        if (random.nextDouble() < chance(ServerConfig.EVOLUTION_SPIDER_INVISIBLE.get(), progression, difficulty)) {
            spider.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, -1));
        } else if (random.nextDouble() < chance(ServerConfig.EVOLUTION_SPIDER_EFFECT.get(), progression, difficulty)) {
            Holder<MobEffect> effect = SPIDER_EFFECTS.get(random.nextInt(SPIDER_EFFECTS.size()));
            if (!spider.hasEffect(effect)) spider.addEffect(new MobEffectInstance(effect, -1));
        }
    }

    private static void improveEquipment(Mob mob, ServerLevel level, double progression,
                                         DifficultyInstance difficulty, RandomSource random) {
        if (random.nextDouble() < chance(ServerConfig.EVOLUTION_ARMOR_CHANCE.get(), progression, difficulty)) {
            int baseTier = random.nextInt(4);
            for (int slot = 0; slot < ARMOR_SLOTS.length; slot++) {
                if (mob.getItemBySlot(ARMOR_SLOTS[slot]).isEmpty() && random.nextFloat() < .75F) {
                    mob.setItemSlot(ARMOR_SLOTS[slot], new ItemStack(ARMOR_TIERS[baseTier][slot]));
                }
            }
        }

        if (random.nextDouble() < chance(ServerConfig.EVOLUTION_BETTER_MATERIAL.get(), progression, difficulty)) {
            List<Integer> occupied = new ArrayList<>();
            for (int slot = 0; slot < ARMOR_SLOTS.length; slot++) if (!mob.getItemBySlot(ARMOR_SLOTS[slot]).isEmpty()) occupied.add(slot);
            if (!occupied.isEmpty()) {
                int slot = occupied.get(random.nextInt(occupied.size()));
                ItemStack old = mob.getItemBySlot(ARMOR_SLOTS[slot]);
                int tier = armorTier(old.getItem(), slot);
                if (tier >= 0 && tier < ARMOR_TIERS.length - 1) {
                    ItemStack upgraded = new ItemStack(ARMOR_TIERS[tier + 1][slot]);
                    upgraded.applyComponents(old.getComponentsPatch());
                    mob.setItemSlot(ARMOR_SLOTS[slot], upgraded);
                }
            }
        }

        if (random.nextDouble() < chance(ServerConfig.EVOLUTION_ENCHANTED_EQUIPMENT.get(), progression, difficulty)) {
            List<ItemStack> candidates = new ArrayList<>();
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                if (mob instanceof WitherSkeleton && slot == EquipmentSlot.MAINHAND) continue;
                ItemStack stack = mob.getItemBySlot(slot);
                if (!stack.isEmpty() && stack.isEnchantable()
                        && stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty()) candidates.add(stack);
            }
            if (!candidates.isEmpty()) {
                ItemStack stack = candidates.get(random.nextInt(candidates.size()));
                EnchantmentHelper.enchantItem(random, stack, 5 + random.nextInt(16), level.registryAccess(), java.util.Optional.empty());
            }
        }
    }

    private static void improveWitherSkeletonWeapon(WitherSkeleton skeleton, ServerLevel level, double progression,
                                                    DifficultyInstance difficulty, RandomSource random) {
        ItemStack current = skeleton.getMainHandItem();
        if (!current.is(Items.STONE_SWORD)) return;
        int maximumSharpness = sharpnessCeiling(progression);
        var enchantments = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);

        if (random.nextDouble() < chance(ServerConfig.EVOLUTION_WITHER_SKELETON_IRON_SWORD.get(), progression, difficulty)) {
            ItemStack ironSword = new ItemStack(Items.IRON_SWORD);
            int sharpness = random.nextInt(maximumSharpness + 1);
            if (sharpness > 0) ironSword.enchant(enchantments.getOrThrow(Enchantments.SHARPNESS), sharpness);
            if (random.nextDouble() < ServerConfig.EVOLUTION_WITHER_SKELETON_FIRE_ASPECT.get()) {
                ironSword.enchant(enchantments.getOrThrow(Enchantments.FIRE_ASPECT), 1);
            }
            skeleton.setItemSlot(EquipmentSlot.MAINHAND, ironSword);
        } else if (random.nextDouble() < chance(ServerConfig.EVOLUTION_WITHER_SKELETON_SHARPNESS.get(), progression, difficulty)) {
            current.enchant(enchantments.getOrThrow(Enchantments.SHARPNESS), 1 + random.nextInt(maximumSharpness));
        }
    }

    static int sharpnessCeiling(double progression) {
        return Math.clamp((int) Math.ceil(Math.clamp(progression, 0.0, 1.0) * 3.0), 1, 3);
    }

    static void improveZombieLeader(Zombie zombie, double progression,
                                    DifficultyInstance difficulty, RandomSource random) {
        var health = zombie.getAttribute(Attributes.MAX_HEALTH);
        var reinforcements = zombie.getAttribute(Attributes.SPAWN_REINFORCEMENTS_CHANCE);
        if (health == null || reinforcements == null) return;
        if (health.hasModifier(ZOMBIE_LEADER_BONUS)) {
            // Vanilla creates leaders at their old health value after raising maximum health.
            zombie.setHealth(zombie.getMaxHealth());
            return;
        }
        if (random.nextDouble() >= chance(ServerConfig.EVOLUTION_ZOMBIE_LEADER.get(), progression, difficulty)) return;

        float healthRatio = zombie.getMaxHealth() <= 0.0F ? 1.0F : zombie.getHealth() / zombie.getMaxHealth();
        reinforcements.addOrReplacePermanentModifier(new AttributeModifier(
                ZOMBIE_LEADER_BONUS, random.nextDouble() * .25 + .50, AttributeModifier.Operation.ADD_VALUE));
        health.addOrReplacePermanentModifier(new AttributeModifier(
                ZOMBIE_LEADER_BONUS, random.nextDouble() * 3.0 + 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        zombie.setCanBreakDoors(true);
        zombie.setHealth(Math.min(zombie.getMaxHealth(), healthRatio * zombie.getMaxHealth()));
    }

    private static int armorTier(Item item, int slot) {
        for (int tier = 0; tier < ARMOR_TIERS.length; tier++) if (ARMOR_TIERS[tier][slot] == item) return tier;
        return -1;
    }

    private static void trySkeletonTrap(LightningBolt lightning, ServerLevel level) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) return;
        double progression = EvolutionProgression.snapshot(level.getServer()).total();
        DifficultyInstance difficulty = level.getCurrentDifficultyAt(lightning.blockPosition());
        if (level.getRandom().nextDouble() >= chance(ServerConfig.EVOLUTION_SKELETON_TRAP.get(), progression, difficulty)
                || !level.getEntitiesOfClass(SkeletonHorse.class, lightning.getBoundingBox().inflate(8.0), SkeletonHorse::isTrap).isEmpty()) return;
        SkeletonHorse horse = EntityTypes.SKELETON_HORSE.create(level, EntitySpawnReason.JOCKEY);
        if (horse == null) return;
        horse.snapTo(lightning.getX(), lightning.getY(), lightning.getZ(), lightning.getYRot(), 0.0F);
        horse.setTrap(true);
        horse.setAge(0);
        level.addFreshEntity(horse);
    }

    /** Additive bonus stays below its configured cap; vanilla local difficulty supplies the final 90%-100% weight. */
    public static double chance(double maximum, double progression, DifficultyInstance difficulty) {
        return Math.clamp(maximum * progression * (.90 + .10 * difficulty.getSpecialMultiplier()), 0.0, maximum);
    }

    private EvolutionRareEvents() {}
}
