package com.vanillatweaks.beacon;

import net.minecraft.core.BlockPos;
import java.util.List;

public record DirectionalBeaconPath(BlockPos beaconPos, List<DirectionalBeaconSegment> segments) {}
