# Armor Trim Synergy implementation plan (Minecraft 1.21.1 / NeoForge 21.1)

## Verified vanilla representation

- Armor trims are stored in `DataComponents.TRIM` as `ArmorTrim`.
- `ArmorTrim.pattern()` and `ArmorTrim.material()` return registry holders. Their keys are compared with `TrimPatterns` and `TrimMaterials`.
- Helmet, chestplate, leggings and boots are counted independently. Untrimmed pieces are ignored.
- Tier calculation is 0 for one piece, I for two or three pieces, and II/full set for four pieces.

## Vanilla mechanics inspected

- Passive effects use vanilla `MobEffectInstance`; no custom effects are registered. Equipment changes and a low-frequency server refresh maintain them.
- Independent external effects are tracked through `MobEffectEvent.Added`. Equal trim/external levels gain at most one level; otherwise the greater level wins.
- Damage modifiers use `LivingIncomingDamageEvent`, before vanilla armor/enchantment/effect reductions. Order is: trim source reduction, vanilla armor/toughness, enchantments, then vanilla Resistance according to the normal damage pipeline.
- Physical damage is identified through `vanillatweaks:physical_damage_sources`; explosions through `vanillatweaks:explosion_damage_sources`.
- XP uses server-side `PlayerXpEvent.XpChange`, so the final XP still follows vanilla Mending handling.
- Armor Unbreaking uses vanilla's armor rule: before the normal `1 / (level + 1)` durability roll, armor has a 60% chance to ignore Unbreaking. Equivalently, durability is consumed with probability `0.6 + 0.4 / (level + 1)`. Diamond Trim supplies a virtual level capped at IV and only for equipped armor pieces carrying Diamond material.
- Effective Fortune requires a narrow loot-context hook because NeoForge has no event that substitutes an enchantment level only while a block loot table is evaluated.
- Villager prices require a server-side offer-cost hook so demand, reputation and Hero of the Village remain vanilla inputs.
- Piglin neutrality and bartering require narrow hooks in the vanilla predicates/loot-table invocation; Piglin Brutes are not included.
- Potion duration requires source-aware hooks at drink, splash and lingering application sites; commands, food, beacons and armor effects are excluded.
- Copper pickup range requires ItemEntity/ExperienceOrb targeting hooks. It never changes interaction or attack reach.
- Quartz detection is event-driven from a legitimate block break, bounded, chunk-safe and client-temporary.

## Feature routing

| Group | Implementation |
|---|---|
| Loadout/counting/config | EVENT + data component/registry holders |
| Pattern effects and Raiser | EFFECT + EVENT |
| Iron/Netherite reductions | DAMAGE HOOK |
| Netherite knockback | EVENT |
| Lapis XP | EVENT |
| Diamond durability | EVENT (`ArmorHurtEvent`) |
| Emerald Fortune | LOOT CONTEXT / MIXIN REQUIRED |
| Emerald trading | MIXIN REQUIRED |
| Gold neutrality/bartering | MIXIN REQUIRED |
| Amethyst potion duration | MIXIN REQUIRED |
| Copper pickup | MIXIN REQUIRED |
| Quartz vein reveal | EVENT + client payload/rendering |
| Tooltip | EVENT |

Mixins are restricted to cases where NeoForge 21.1 exposes no source-aware or context-replacement event.
