package com.vanillatweaks.enchantment;

import com.vanillatweaks.config.ServerConfig;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import net.minecraft.tags.ItemTags;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

/** Single source of truth for item validity and merge compatibility. */
public final class EnchantmentCompatibilityRegistry {
    private static final Set<ResourceKey<Enchantment>> DURABILITY = Set.of(
            Enchantments.UNBREAKING, Enchantments.MENDING, Enchantments.VANISHING_CURSE);
    private static final Set<ResourceKey<Enchantment>> DAMAGE = Set.of(
            Enchantments.SHARPNESS, Enchantments.SMITE, Enchantments.BANE_OF_ARTHROPODS);
    private static final Set<ResourceKey<Enchantment>> PROTECTIONS = Set.of(
            Enchantments.PROTECTION, Enchantments.FIRE_PROTECTION,
            Enchantments.BLAST_PROTECTION, Enchantments.PROJECTILE_PROTECTION);
    private static final Set<ResourceKey<Enchantment>> MINING = Set.of(
            Enchantments.EFFICIENCY, Enchantments.FORTUNE, Enchantments.SILK_TOUCH);

    public static boolean isEnchantmentValidForItem(ItemStack stack, Holder<Enchantment> enchantment) {
        if (stack.isEmpty()) return false;
        if (!ServerConfig.UNIFIED_ENCHANTMENTS.get()) return enchantment.value().isSupportedItem(stack);

        Item item = stack.getItem();
        if (stack.is(ItemTags.SWORDS)) return in(enchantment, DURABILITY)
                || is(enchantment, Enchantments.SHARPNESS, Enchantments.SMITE, Enchantments.BANE_OF_ARTHROPODS,
                Enchantments.KNOCKBACK, Enchantments.FIRE_ASPECT, Enchantments.LOOTING, Enchantments.SWEEPING_EDGE);
        if (stack.is(ItemTags.AXES)) return in(enchantment, DURABILITY) || in(enchantment, MINING)
                || ServerConfig.ALLOW_SWORD_ENCHANTMENTS_AXES.get() && is(enchantment,
                Enchantments.SHARPNESS, Enchantments.SMITE, Enchantments.BANE_OF_ARTHROPODS,
                Enchantments.KNOCKBACK, Enchantments.FIRE_ASPECT)
                || ServerConfig.ALLOW_LOOTING_AXES.get() && enchantment.is(Enchantments.LOOTING);
        if (stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.SHOVELS) || stack.is(ItemTags.HOES))
            return in(enchantment, DURABILITY) || in(enchantment, MINING);
        if (item instanceof ShearsItem) return in(enchantment, DURABILITY) || in(enchantment, MINING);
        if (item instanceof ShieldItem) return in(enchantment, DURABILITY)
                || ServerConfig.ALLOW_THORNS_SHIELD.get() && enchantment.is(Enchantments.THORNS);
        if (stack.is(Items.ELYTRA)) return in(enchantment, DURABILITY)
                || enchantment.is(Enchantments.BINDING_CURSE)
                || ServerConfig.ALLOW_PROTECTION_ELYTRA.get() && in(enchantment, PROTECTIONS)
                || ServerConfig.ALLOW_FEATHER_FALLING_ELYTRA.get() && enchantment.is(Enchantments.FEATHER_FALLING);
        if (isHorseArmor(stack))
            return ServerConfig.HORSE_ARMOR_ENCHANTMENTS.get() && (in(enchantment, PROTECTIONS)
                    || is(enchantment, Enchantments.FEATHER_FALLING, Enchantments.FROST_WALKER));
        if (stack.is(ItemTags.HEAD_ARMOR)) return armor(enchantment, EquipmentSlot.HEAD);
        if (stack.is(ItemTags.CHEST_ARMOR)) return armor(enchantment, EquipmentSlot.CHEST);
        if (stack.is(ItemTags.LEG_ARMOR)) return armor(enchantment, EquipmentSlot.LEGS);
        if (stack.is(ItemTags.FOOT_ARMOR)) return armor(enchantment, EquipmentSlot.FEET);
        if (item instanceof BowItem) return in(enchantment, DURABILITY) || is(enchantment,
                Enchantments.POWER, Enchantments.PUNCH, Enchantments.FLAME, Enchantments.INFINITY);
        if (item instanceof CrossbowItem) return in(enchantment, DURABILITY) || is(enchantment,
                Enchantments.QUICK_CHARGE, Enchantments.MULTISHOT, Enchantments.PIERCING)
                || ServerConfig.ALLOW_INFINITY_CROSSBOW.get() && enchantment.is(Enchantments.INFINITY);
        if (item instanceof TridentItem) return in(enchantment, DURABILITY) || is(enchantment,
                Enchantments.IMPALING, Enchantments.LOYALTY, Enchantments.CHANNELING, Enchantments.RIPTIDE)
                || ServerConfig.ALLOW_COMBAT_TRIDENTS.get() && is(enchantment,
                Enchantments.SHARPNESS, Enchantments.SMITE, Enchantments.BANE_OF_ARTHROPODS,
                Enchantments.KNOCKBACK, Enchantments.FIRE_ASPECT, Enchantments.LOOTING);
        if (item instanceof MaceItem) return in(enchantment, DURABILITY) || is(enchantment,
                Enchantments.DENSITY, Enchantments.BREACH, Enchantments.WIND_BURST,
                Enchantments.SMITE, Enchantments.BANE_OF_ARTHROPODS, Enchantments.FIRE_ASPECT);
        if (item instanceof FishingRodItem) return in(enchantment, DURABILITY)
                || is(enchantment, Enchantments.LUCK_OF_THE_SEA, Enchantments.LURE);
        if (item instanceof BrushItem) return in(enchantment, DURABILITY) || enchantment.is(Enchantments.EFFICIENCY);
        if (item == Items.FLINT_AND_STEEL || item == Items.CARROT_ON_A_STICK || item == Items.WARPED_FUNGUS_ON_A_STICK)
            return in(enchantment, DURABILITY);
        return false;
    }

    public static boolean isHorseArmor(ItemStack stack) {
        return stack.is(Items.LEATHER_HORSE_ARMOR) || stack.is(Items.COPPER_HORSE_ARMOR)
                || stack.is(Items.IRON_HORSE_ARMOR) || stack.is(Items.GOLDEN_HORSE_ARMOR)
                || stack.is(Items.DIAMOND_HORSE_ARMOR) || stack.is(Items.NETHERITE_HORSE_ARMOR);
    }
    private static boolean armor(Holder<Enchantment> enchantment, EquipmentSlot slot) {
        if (in(enchantment, DURABILITY) || in(enchantment, PROTECTIONS)
                || is(enchantment, Enchantments.THORNS, Enchantments.BINDING_CURSE)) return true;
        return switch (slot) {
            case HEAD -> is(enchantment, Enchantments.RESPIRATION, Enchantments.AQUA_AFFINITY);
            case LEGS -> enchantment.is(Enchantments.SWIFT_SNEAK);
            case FEET -> is(enchantment, Enchantments.FEATHER_FALLING, Enchantments.DEPTH_STRIDER,
                    Enchantments.FROST_WALKER, Enchantments.SOUL_SPEED);
            default -> false;
        };
    }

    public static boolean compatible(Holder<Enchantment> a, Holder<Enchantment> b) {
        if (!ServerConfig.UNIFIED_ENCHANTMENTS.get()) return Enchantment.areCompatible(a, b);
        if (sameGroup(a, b, PROTECTIONS)) return ServerConfig.ALLOW_COMBINED_PROTECTIONS.get();
        if (sameGroup(a, b, DAMAGE)) return ServerConfig.ALLOW_COMBINED_WEAPON_DAMAGE.get();
        if (pair(a,b,Enchantments.INFINITY,Enchantments.MENDING)) return ServerConfig.ALLOW_INFINITY_WITH_MENDING.get();
        if (pair(a,b,Enchantments.MULTISHOT,Enchantments.PIERCING)) return ServerConfig.ALLOW_MULTISHOT_PIERCING.get();
        if (pair(a,b,Enchantments.LOYALTY,Enchantments.RIPTIDE)) return ServerConfig.ALLOW_LOYALTY_RIPTIDE.get();
        if (pair(a,b,Enchantments.CHANNELING,Enchantments.RIPTIDE)) return ServerConfig.ALLOW_CHANNELING_RIPTIDE.get();
        if (pair(a,b,Enchantments.DENSITY,Enchantments.BREACH)) return ServerConfig.ALLOW_DENSITY_BREACH.get();
        if (pair(a,b,Enchantments.FORTUNE,Enchantments.SILK_TOUCH)) return ServerConfig.ALLOW_FORTUNE_SILK_TOUCH.get();
        if (pair(a,b,Enchantments.DEPTH_STRIDER,Enchantments.FROST_WALKER)) return ServerConfig.ALLOW_DEPTH_FROST_WALKER.get();
        return Enchantment.areCompatible(a,b);
    }

    /** Compatibility alias retained for existing integrations. */
    public static boolean supports(ItemStack stack, Holder<Enchantment> enchantment, boolean ignoredVanillaResult) {
        return isEnchantmentValidForItem(stack, enchantment);
    }

    public static boolean isMiningDropModeItem(ItemStack stack) {
        Item item = stack.getItem();
        return stack.is(ItemTags.AXES) || stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.SHOVELS)
                || stack.is(ItemTags.HOES) || item instanceof ShearsItem;
    }

    private static boolean in(Holder<Enchantment> value, Set<ResourceKey<Enchantment>> group) {
        return value.unwrapKey().filter(group::contains).isPresent();
    }
    @SafeVarargs private static boolean is(Holder<Enchantment> value, ResourceKey<Enchantment>... keys) {
        for (var key : keys) if (value.is(key)) return true;
        return false;
    }
    private static boolean sameGroup(Holder<Enchantment>a,Holder<Enchantment>b,Set<ResourceKey<Enchantment>>g){return in(a,g)&&in(b,g);}
    private static boolean pair(Holder<Enchantment>a,Holder<Enchantment>b,ResourceKey<Enchantment>x,ResourceKey<Enchantment>y){return a.is(x)&&b.is(y)||a.is(y)&&b.is(x);}
    private EnchantmentCompatibilityRegistry() {}
}
