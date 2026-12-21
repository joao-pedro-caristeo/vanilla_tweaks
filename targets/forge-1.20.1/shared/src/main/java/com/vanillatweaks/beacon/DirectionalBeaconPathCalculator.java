package com.vanillatweaks.beacon;

import com.vanillatweaks.config.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.util.FastColor;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class DirectionalBeaconPathCalculator {
    private record Step(BlockPos pos, Direction direction) {}

    public static DirectionalBeaconPath calculate(Level level, BeaconBlockEntity beacon) {
        int remaining = ServerConfig.MAXIMUM_BEACON_BEAM_DISTANCE.get();
        int redirects = 0;
        Direction direction = Direction.UP;
        BlockPos cursor = beacon.getBlockPos().above();
        BlockPos segmentStart = beacon.getBlockPos();
        int segmentLength = 1;
        int color = 0xFFFFFFFF;
        boolean visible = true;
        List<DirectionalBeaconSegment> result = new ArrayList<>();
        Set<Step> visited = new HashSet<>();

        while (remaining-- > 0 && level.hasChunkAt(cursor) && visited.add(new Step(cursor.immutable(), direction))) {
            BlockState state = level.getBlockState(cursor);
            if (state.is(Blocks.TINTED_GLASS)) {
                add(result, segmentStart, direction, segmentLength, color, visible, null);
                visible = false;
                segmentStart = cursor.immutable();
                segmentLength = 0;
            } else if (state.getBlock() instanceof AmethystClusterBlock) {
                Direction next = state.getValue(AmethystClusterBlock.FACING);
                boolean allowed = next != Direction.DOWN || ServerConfig.ALLOW_DOWNWARD_BEACON_REDIRECT.get();
                if (!allowed || ++redirects > ServerConfig.MAXIMUM_BEACON_REDIRECTS.get()) break;
                add(result, segmentStart, direction, segmentLength, color, visible, cursor.immutable());
                direction = next;
                segmentStart = cursor.immutable();
                segmentLength = 0;
            } else {
                Integer multiplier = state.getBlock() instanceof net.minecraft.world.level.block.BeaconBeamBlock beam ? rgb(beam.getColor().getTextureDiffuseColors()) : null;
                if (multiplier != null) {
                    int nextColor = color == 0xFFFFFFFF ? multiplier : average(color,multiplier);
                    if (nextColor != color) {
                        add(result, segmentStart, direction, segmentLength, color, visible, null);
                        segmentStart = cursor.immutable();
                        segmentLength = 0;
                        color = nextColor;
                    }
                } else if (state.getLightBlock(level, cursor) >= 15 && !state.is(Blocks.BEDROCK)) {
                    break;
                }
            }
            segmentLength++;
            cursor = cursor.relative(direction);
        }
        add(result, segmentStart, direction, segmentLength, color, visible, null);
        return new DirectionalBeaconPath(beacon.getBlockPos(), List.copyOf(result));
    }

    private static int rgb(float[] c){return 0xFF000000|((int)(c[0]*255)<<16)|((int)(c[1]*255)<<8)|(int)(c[2]*255);}
    private static int average(int a,int b){return 0xFF000000|((((a>>16&255)+(b>>16&255))/2)<<16)|((((a>>8&255)+(b>>8&255))/2)<<8)|(((a&255)+(b&255))/2);}
    private static void add(List<DirectionalBeaconSegment> out, BlockPos start, Direction direction, int length,
                            int color, boolean visible, BlockPos redirector) {
        if (length > 0) out.add(new DirectionalBeaconSegment(start, direction, length, color, visible, redirector));
    }
    private DirectionalBeaconPathCalculator() {}
}
