package com.vanillatweaks.beacon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public record DirectionalBeaconSegment(BlockPos start, Direction direction, int length, int color, boolean visible,
                                       BlockPos redirector) {}
