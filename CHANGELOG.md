# Changelog

## 1.1.3

- Fixed: the Grindstone no longer lets you take an extracted enchantment without the experience levels it costs. The book now stays in the result slot until you have enough levels. Creative mode is unchanged. Minecraft 1.20.1 already had this check.
- Added Spanish (es_es) translation.
- The mod is now explicitly licensed under MIT, with a LICENSE file in the repository.
- Notes now point to the separate Spawner Tweaks mod for spawner upgrades.

## Compatibility ports for 1.1.2

- Added build targets for Minecraft 1.21.11, 26.2 and 26.3 across Fabric, Forge and NeoForge.
- Carried over Happy Ghast horn linking and speed, Silk Touch spawner collection and the existing gameplay settings.
- Adapted inventory controls, the spyglass overlay and recipe unlock data to the APIs used by each target.

## 1.1.2

- Minecraft 26.4: Link a Goat Horn to an adult harnessed Happy Ghast by sneak-right-clicking, then blow the horn to summon the loaded Ghast safely nearby in the same dimension. The owner can release the link with the same interaction.
- Minecraft 26.4: Doubled adult Happy Ghast flight and movement speed. Both additions have independent server configuration switches.

## 1.1.1

- Removed spawner upgrades, modifier interactions, status summaries, spawn sound suppression and spawner-specific mob bonuses. These mechanics are intended for the separate Spawner Tweaks mod.
- Kept Silk Touch spawner collection and placement, with its existing Netherite Pickaxe requirement and independent configuration.
- Preserved native spawner fields and legacy metadata in existing worlds for compatibility.
- All other gameplay features retain their existing behavior and configuration.

## 1.1.0

### Compatibility

- Added Forge and Fabric builds for Minecraft 1.20.1 (Java 17).
- Added a Fabric build for Minecraft 1.21.1 (Java 21), alongside the existing NeoForge build.
- Added Forge, Fabric and NeoForge builds for Minecraft 26.4 (Java 25).
- Fabric releases require the Fabric API matching their Minecraft version. Equipment-slot integrations remain optional.
- All release files target both the client and dedicated server.
- All Fabric builds and Forge 1.20.1 use persistent properties-based configuration; the other targets use loader-native TOML files.

### Gameplay and technical changes

- Ported vanilla mining and movement synergies, configurable spawner upgrades, armor-trim synergies, unified enchantments, tool mode switching, auto-tool selection, alternative vanilla recipes, mount improvements, world evolution, inventory and Bundle totems, spyglass controls, directional beacons, and trade cycling to the supported loader APIs.
- Adapted saves, item and block-entity components, networking, recipes, recipe-book unlocks, registries, client rendering, and commands for the target Minecraft versions.
- Forge 1.20.1 release JARs use SRG-remapped bytecode and a matching Mixin refmap.
- Added a build script to collect separately named release artifacts for all seven targets.

### Minecraft 1.20.1 differences

- Maces, Bogged, Trial Chambers, and Flow and Bolt trim patterns are unavailable in the underlying Minecraft version. Their specific features are therefore unavailable in these ports.
- World Evolution redistributes the Trial Chambers contribution proportionally to the remaining milestones.
- The experimental vanilla Bundle is enabled automatically.
- The properties files are `config/vanillatweaks-startup.properties`, `config/vanillatweaks-server.properties` and `config/vanillatweaks-client.properties`; settings are loaded at startup.

For installation requirements and build commands, see [README.md](README.md). For the full feature descriptions, see [FEATURES.md](FEATURES.md).
