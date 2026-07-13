package com.vanillatweaks.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Client-only presentation and controls. None of these values affect server gameplay. */
public final class ClientConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue SPYGLASS_IMPROVEMENTS =
            B.comment("Enables quick spyglass access, scroll zoom and crosshair hiding.")
                    .define("spyglassImprovementsEnabled", true);
    public static final ModConfigSpec.DoubleValue SPYGLASS_MINIMUM_FOV_MULTIPLIER =
            B.comment("Strongest scroll zoom. Vanilla spyglass zoom is 0.10.")
                    .defineInRange("spyglassMinimumFovMultiplier", 0.025, 0.01, 0.10);
    public static final ModConfigSpec.DoubleValue SPYGLASS_MAXIMUM_FOV_MULTIPLIER =
            B.comment("Weakest scroll zoom. Vanilla spyglass zoom is 0.10.")
                    .defineInRange("spyglassMaximumFovMultiplier", 0.25, 0.10, 1.0);
    public static final ModConfigSpec.IntValue SPYGLASS_ZOOM_STEPS =
            B.comment("Number of mouse-wheel intervals between minimum and maximum zoom.")
                    .defineInRange("spyglassZoomSteps", 12, 2, 40);

    public static final ModConfigSpec SPEC = B.build();

    private ClientConfig() {}
}
