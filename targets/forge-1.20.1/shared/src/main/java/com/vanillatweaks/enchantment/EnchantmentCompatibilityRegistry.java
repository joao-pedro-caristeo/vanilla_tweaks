package com.vanillatweaks.enchantment;

import com.vanillatweaks.config.ServerConfig;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

/** Single source of truth for item validity and merge compatibility. */
public final class EnchantmentCompatibilityRegistry {
    private static final Set<Enchantment> DURABILITY = Set.of(
            Enchantments.UNBREAKING, Enchantments.MENDING, Enchantments.VANISHING_CURSE);
    private static final Set<Enchantment> DAMAGE = Set.of(
            Enchantments.SHARPNESS, Enchantments.SMITE, Enchantments.BANE_OF_ARTHROPODS);
    private static final Set<Enchantment> PROTECTIONS = Set.of(
            Enchantments.ALL_DAMAGE_PROTECTION, Enchantments.FIRE_PROTECTION,
            Enchantments.BLAST_PROTECTION, Enchantments.PROJECTILE_PROTECTION);
    private static final Set<Enchantment> MINING = Set.of(
            Enchantments.BLOCK_EFFICIENCY, Enchantments.BLOCK_FORTUNE, Enchantments.SILK_TOUCH);

    public static boolean isEnchantmentValidForItem(ItemStack stack, Enchantment enchantment) {
        if (stack.isEmpty()) return false;
        if (!ServerConfig.UNIFIED_ENCHANTMENTS.get()) return enchantment.canEnchant(stack);

        Item item = stack.getItem();
        if (item instanceof SwordItem) return in(enchantment, DURABILITY)
                || is(enchantment, Enchantments.SHARPNESS, Enchantments.SMITE, Enchantments.BANE_OF_ARTHROPODS,
                Enchantments.KNOCKBACK, Enchantments.FIRE_ASPECT, Enchantments.MOB_LOOTING, Enchantments.SWEEPING_EDGE);
        if (item instanceof AxeItem) return in(enchantment, DURABILITY) || in(enchantment, MINING)
                || ServerConfig.ALLOW_SWORD_ENCHANTMENTS_AXES.get() && is(enchantment,
                Enchantments.SHARPNESS, Enchantments.SMITE, Enchantments.BANE_OF_ARTHROPODS,
                Enchantments.KNOCKBACK, Enchantments.FIRE_ASPECT)
                || ServerConfig.ALLOW_LOOTING_AXES.get() && (enchantment == Enchantments.MOB_LOOTING);
        if (item instanceof PickaxeItem || item instanceof ShovelItem || item instanceof HoeItem)
            return in(enchantment, DURABILITY) || in(enchantment, MINING);
        if (item instanceof ShearsItem) return in(enchantment, DURABILITY) || in(enchantment, MINING);
        if (item instanceof ShieldItem) return in(enchantment, DURABILITY)
                || ServerConfig.ALLOW_THORNS_SHIELD.get() && (enchantment == Enchantments.THORNS);
        if (item instanceof ElytraItem) return in(enchantment, DURABILITY)
                || (enchantment == Enchantments.BINDING_CURSE)
                || ServerConfig.ALLOW_PROTECTION_ELYTRA.get() && in(enchantment, PROTECTIONS)
                || ServerConfig.ALLOW_FEATHER_FALLING_ELYTRA.get() && (enchantment == Enchantments.FALL_PROTECTION);
        if (item instanceof HorseArmorItem)
            return ServerConfig.HORSE_ARMOR_ENCHANTMENTS.get() && (in(enchantment, PROTECTIONS)
                    || is(enchantment, Enchantments.FALL_PROTECTION, Enchantments.FROST_WALKER));
        if (item instanceof ArmorItem armor) return armor(enchantment, armor.getEquipmentSlot());
        if (item instanceof BowItem) return in(enchantment, DURABILITY) || is(enchantment,
                Enchantments.POWER_ARROWS, Enchantments.PUNCH_ARROWS, Enchantments.FLAMING_ARROWS, Enchantments.INFINITY_ARROWS);
        if (item instanceof CrossbowItem) return in(enchantment, DURABILITY) || is(enchantment,
                Enchantments.QUICK_CHARGE, Enchantments.MULTISHOT, Enchantments.PIERCING)
                || ServerConfig.ALLOW_INFINITY_CROSSBOW.get() && enchantment == Enchantments.INFINITY_ARROWS
                || ServerConfig.ALLOW_POWER_CROSSBOW.get() && enchantment == Enchantments.POWER_ARROWS
                || ServerConfig.ALLOW_FLAME_CROSSBOW.get() && enchantment == Enchantments.FLAMING_ARROWS;
        if (item instanceof TridentItem) return in(enchantment, DURABILITY) || is(enchantment,
                Enchantments.IMPALING, Enchantments.LOYALTY, Enchantments.CHANNELING, Enchantments.RIPTIDE)
                || ServerConfig.ALLOW_COMBAT_TRIDENTS.get() && is(enchantment,
                Enchantments.SHARPNESS, Enchantments.SMITE, Enchantments.BANE_OF_ARTHROPODS,
                Enchantments.KNOCKBACK, Enchantments.FIRE_ASPECT, Enchantments.MOB_LOOTING);
        if (item instanceof FishingRodItem) return in(enchantment, DURABILITY)
                || is(enchantment, Enchantments.FISHING_LUCK, Enchantments.FISHING_SPEED);
        if (item instanceof BrushItem) return in(enchantment, DURABILITY) || (enchantment == Enchantments.BLOCK_EFFICIENCY);
        if (item == Items.FLINT_AND_STEEL || item == Items.CARROT_ON_A_STICK || item == Items.WARPED_FUNGUS_ON_A_STICK)
            return in(enchantment, DURABILITY);
        return false;
    }

    private static boolean armor(Enchantment enchantment, EquipmentSlot slot) {
        if (in(enchantment, DURABILITY) || in(enchantment, PROTECTIONS)
                || is(enchantment, Enchantments.THORNS, Enchantments.BINDING_CURSE)) return true;
        return switch (slot) {
            case HEAD -> is(enchantment, Enchantments.RESPIRATION, Enchantments.AQUA_AFFINITY);
            case LEGS -> (enchantment == Enchantments.SWIFT_SNEAK);
            case FEET -> is(enchantment, Enchantments.FALL_PROTECTION, Enchantments.DEPTH_STRIDER,
                    Enchantments.FROST_WALKER, Enchantments.SOUL_SPEED);
            default -> false;
        };
    }

    public static boolean compatible(Enchantment a, Enchantment b) {
        if (!ServerConfig.UNIFIED_ENCHANTMENTS.get()) return a.isCompatibleWith(b);
        if (sameGroup(a, b, PROTECTIONS)) return ServerConfig.ALLOW_COMBINED_PROTECTIONS.get();
        if (sameGroup(a, b, DAMAGE)) return ServerConfig.ALLOW_COMBINED_WEAPON_DAMAGE.get();
        if (pair(a,b,Enchantments.INFINITY_ARROWS,Enchantments.MENDING)) return ServerConfig.ALLOW_INFINITY_WITH_MENDING.get();
        if (pair(a,b,Enchantments.MULTISHOT,Enchantments.PIERCING)) return ServerConfig.ALLOW_MULTISHOT_PIERCING.get();
        if (pair(a,b,Enchantments.LOYALTY,Enchantments.RIPTIDE)) return ServerConfig.ALLOW_LOYALTY_RIPTIDE.get();
        if (pair(a,b,Enchantments.CHANNELING,Enchantments.RIPTIDE)) return ServerConfig.ALLOW_CHANNELING_RIPTIDE.get();
        if (pair(a,b,Enchantments.BLOCK_FORTUNE,Enchantments.SILK_TOUCH)) return ServerConfig.ALLOW_FORTUNE_SILK_TOUCH.get();
        if (pair(a,b,Enchantments.DEPTH_STRIDER,Enchantments.FROST_WALKER)) return ServerConfig.ALLOW_DEPTH_FROST_WALKER.get();
        return a.isCompatibleWith(b);
    }

    /** Compatibility alias retained for existing integrations. */
    public static boolean supports(ItemStack stack, Enchantment enchantment, boolean ignoredVanillaResult) {
        return isEnchantmentValidForItem(stack, enchantment);
    }

    public static boolean isMiningDropModeItem(ItemStack stack) {
        Item item = stack.getItem();
        return item instanceof AxeItem || item instanceof PickaxeItem || item instanceof ShovelItem
                || item instanceof HoeItem || item instanceof ShearsItem;
    }

    private static boolean in(Enchantment value, Set<Enchantment> group) {
        return group.contains(value);
    }
    @SafeVarargs private static boolean is(Enchantment value, Enchantment... keys) {
        for (var key : keys) if (value == key) return true;
        return false;
    }
    private static boolean sameGroup(Enchantment a,Enchantment b,Set<Enchantment>g){return in(a,g)&&in(b,g);}
    private static boolean pair(Enchantment a,Enchantment b,Enchantment x,Enchantment y){return a==x&&b==y||a==y&&b==x;}
    private EnchantmentCompatibilityRegistry() {}
}
