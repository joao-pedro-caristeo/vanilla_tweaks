# Vanilla Tweaks — implementation plan

Target: Minecraft 1.21.1, NeoForge 21.1.235, Java 21. All gameplay decisions run on the logical server; the beacon rendering hook is client-only.

| Feature | Classification | Implementation |
|---|---|---|
| Tinted glass beacon | VANILLA HOOK / MIXIN REQUIRED | `BeaconBlockEntity.tick` directly rejects light-blocking states and exposes no event. A redirect changes only Tinted Glass' value for that check. A client-only renderer hook truncates the beam at the first Tinted Glass. Stained Glass remains vanilla. |
| Haste II mining | EVENT + TAG | `PlayerEvent.BreakSpeed`, exact equipment/effect checks, `haste_instant_mine_blocks`. Sets per-player dig speed to the vanilla one-tick threshold; never changes hardness. |
| Heavy mining | EVENT + TAG | `BreakSpeed`; Haste synergy is 1.25x (20% less time), Strength II selects 2x (50% less time) rather than stacking. |
| Fire Resistance mining | VANILLA ANALYSIS | Vanilla 1.21.1 has no on-fire or lava-specific dig-speed penalty. No fabricated bonus is applied. |
| Water Breathing | EVENT | Restores only the 0.2 submerged multiplier while grounded. Airborne penalty remains. Aqua Affinity remains general-purpose. |
| Conduit Power | EVENT | In water only, restores submerged and airborne multipliers. |
| Elytra collision | EVENT | `LivingIncomingDamageEvent`, only `fly_into_wall`, only while fall-flying + Slow Falling. |
| Jump Boost / powder snow | EVENT | Server player tick adds configurable upward momentum only while rising inside Powder Snow. |
| Magma / berry bush | EVENT | Exact vanilla damage type filters; Fire Resistance cancels hot-floor damage and Feather Falling scales berry damage. |
| Frost Walker / powder snow | MIXIN REQUIRED | Powder Snow collision is decided by static `canEntityWalkOnPowderSnow` with no event. A HEAD injection adds Frost Walker, preserving all other collision rules. |
| Silk Touch glass | EVENT + TAG | One-tick threshold in `BreakSpeed`; Diamond/Netherite pickaxe, axe or shovel and Silk Touch. Loot remains vanilla. |

Mixin scope is deliberately limited to three methods. Risks are confined to mods modifying the same beacon tick, beacon render call, or Powder Snow predicate; no vanilla class is overwritten.
