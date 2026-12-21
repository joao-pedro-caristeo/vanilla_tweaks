# Minecraft 1.20.1 compatibility

The Forge and Fabric editions share the sources and converted data packs in
`forge-1.20.1/shared`. Both use Java 17. Forge requires Forge 47.4.32; Fabric requires
Fabric Loader 0.20.1 or newer and Fabric API for Minecraft 1.20.1
(tested against 0.92.13+1.20.1). Curios, Trinkets and Accessories are optional.

The mod uses vanilla NBT for equipment mode, bundles, spawner upgrades and mob influence.
The world-evolution data retains persistent milestones. In Minecraft 1.20.1 there is no
Mace, Bogged, Trial Chamber, Flow trim, or Bolt trim. Those features are unavailable;
the Trial Chamber progression weight is redistributed proportionally among the other
configured landmarks. The existing experimental vanilla Bundle is made available without
requiring the experimental data pack.

Configuration options retain their keys and defaults in the `config/vanillatweaks-startup.properties`,
`config/vanillatweaks-server.properties` and `config/vanillatweaks-client.properties`
files. They load at game startup. Back up existing worlds when changing Minecraft major versions.

The Forge publication file is the `-srg.jar` output, including generated Mixin refmap
and shadow mappings. Fabric publication uses Loom's remapped JAR.
