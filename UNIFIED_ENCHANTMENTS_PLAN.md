# Unified Enchantments implementation plan

Target: Minecraft Java 1.21.1, NeoForge 21.1.235, Java 21.

## Verified internals

- Enchantments are registry holders stored in `DataComponents.ENCHANTMENTS` / `STORED_ENCHANTMENTS` as `ItemEnchantments`.
- Vanilla incompatibility is `Enchantment.areCompatible`, backed by each enchantment's `exclusiveSet`.
- The anvil additionally calls `ItemStack.supportsEnchantment`; this must remain authoritative except for the item/enchantment extensions explicitly listed in the specification.
- `AnvilMenu#createResult` uses the constant 40 both for the survival `Too Expensive` gate and a few vanilla cost paths. The narrow hook changes the gate to the configured maximum while preserving the calculated cost and payment.
- Protection effects are already evaluated through `EnchantmentHelper` and capped by the vanilla damage pipeline. Allowing the enchantments to coexist must not replace this pipeline.
- Weapon damage enchantments are data-driven value effects. Because iterating all three would add them, a narrow `EnchantmentHelper` damage hook must select the greatest applicable damage contribution while still allowing post-attack effects such as Bane's Slowness.
- Fortune and Silk Touch are queried from the tool during block loot-table evaluation. A persistent custom Data Component selects which one is temporarily visible to that evaluation.
- Custom components use `DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, modid)`, a persistent codec and a synchronized stream codec.
- Swap-offhand is validated server-side through the player swap event. Client keybind requests use a minimal custom payload.
- Mining-start selection requires a client request plus server validation/swap. Candidate scoring uses correct-drop eligibility and `ItemStack#getDestroySpeed(BlockState)`; it is event-driven rather than tick-scanned.

## Routing

| Feature | Route |
|---|---|
| Authorized compatibility | ANVIL HOOK + item support hook |
| Anvil maximum cost | ANVIL HOOK |
| Tool mode | DATA COMPONENT |
| Mode toggle/settings | NETWORK PAYLOAD + CLIENT KEYBIND |
| Silk/Fortune selection | LOOT CONTEXT / temporary component hook |
| Protection cap | vanilla pipeline, compatibility only |
| Greatest weapon bonus | DAMAGE HOOK |
| Infinity special ammo | PROJECTILE HOOK |
| Multishot hit grouping | PROJECTILE HOOK + DATA COMPONENT |
| Trident/Mace contextual behavior | PROJECTILE/DAMAGE HOOK |
| Shield Thorns | EVENT |
| Auto Tool Swap | INVENTORY HOOK + NETWORK PAYLOAD |

Mixins are used only where NeoForge has no event capable of changing an enchantment query at the exact vanilla decision point. Every hook returns vanilla behavior when `unifiedEnchantmentsEnabled` or its group option is disabled.

## Implementation order

1. Config and centralized compatibility registry.
2. Anvil cost/compatibility.
3. Persistent Fortune/Silk mode, toggle and tooltip.
4. Contextual loot evaluation.
5. Combat/projectile special cases.
6. Auto Tool Swap and safe inventory restoration.
7. Tags, translations, tests and player documentation.
