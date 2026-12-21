package com.vanillatweaks.config;

import net.minecraftforge.common.ForgeConfigSpec;

/** Client-only presentation and controls. None of these values affect server gameplay. */
public final class ClientConfig {
    private static final ForgeConfigSpec.Builder B = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue SPYGLASS_IMPROVEMENTS =
            B.comment("Enables quick spyglass access, scroll zoom and crosshair hiding.")
                    .define("spyglassImprovementsEnabled", true);
    public static final ForgeConfigSpec.DoubleValue SPYGLASS_MINIMUM_FOV_MULTIPLIER =
            B.comment("Strongest scroll zoom. Vanilla spyglass zoom is 0.10.")
                    .defineInRange("spyglassMinimumFovMultiplier", 0.025, 0.01, 0.10);
    public static final ForgeConfigSpec.DoubleValue SPYGLASS_MAXIMUM_FOV_MULTIPLIER =
            B.comment("Weakest scroll zoom. Vanilla spyglass zoom is 0.10.")
                    .defineInRange("spyglassMaximumFovMultiplier", 0.25, 0.10, 1.0);
    public static final ForgeConfigSpec.IntValue SPYGLASS_ZOOM_STEPS =
            B.comment("Number of mouse-wheel intervals between minimum and maximum zoom.")
                    .defineInRange("spyglassZoomSteps", 12, 2, 40);

    public static final ForgeConfigSpec SPEC = B.build();

    private ClientConfig() {}
}
