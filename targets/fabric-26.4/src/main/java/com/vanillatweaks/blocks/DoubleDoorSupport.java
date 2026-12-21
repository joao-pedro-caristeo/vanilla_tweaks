package com.vanillatweaks.blocks;

import com.vanillatweaks.config.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;

public final class DoubleDoorSupport {
    public static void syncDoor(BlockState original, Level level, BlockPos clickedPos, Player player) {
        if (level.isClientSide() || !ServerConfig.DOUBLE_DOORS.get()) return;
        BlockPos base = original.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER ? clickedPos.below() : clickedPos;
        BlockState source = level.getBlockState(base);
        if (!(source.getBlock() instanceof DoorBlock) || source.getBlock() != original.getBlock()) return;
        boolean newOpen = source.getValue(DoorBlock.OPEN);

        Direction facing = original.getValue(DoorBlock.FACING);
        DoorHingeSide hinge = original.getValue(DoorBlock.HINGE);
        BlockPos pairBase = null;
        for (Direction candidateDirection : Direction.Plane.HORIZONTAL) {
            BlockPos candidatePos = base.relative(candidateDirection);
            if (validDoorPair(original, level.getBlockState(candidatePos), hinge, level.getBlockState(candidatePos.above()))) {
                if (pairBase != null) return;
                pairBase = candidatePos;
            }
        }
        if (pairBase == null) return;
        BlockState pair = level.getBlockState(pairBase);

        setDoorOpen(level, pairBase, pair, newOpen);
        level.gameEvent(player, newOpen ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pairBase);
    }

    public static void syncTrapdoor(BlockState original, Level level, BlockPos pos, Player player) {
        if (level.isClientSide() || !ServerConfig.DOUBLE_TRAPDOORS.get()) return;
        syncHingeless(original, level, pos, player, TrapDoorBlock.FACING, TrapDoorBlock.OPEN, true);
    }

    public static void syncFenceGate(BlockState original, Level level, BlockPos pos, Player player) {
        if (level.isClientSide() || !ServerConfig.DOUBLE_FENCE_GATES.get()) return;
        syncHingeless(original, level, pos, player, FenceGateBlock.FACING, FenceGateBlock.OPEN, false);
    }

    private static void syncHingeless(BlockState original, Level level, BlockPos pos, Player player,
                                      net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.core.Direction> facingProperty,
                                      net.minecraft.world.level.block.state.properties.BooleanProperty openProperty,
                                      boolean waterlogged) {
        BlockState source = level.getBlockState(pos);
        if (source.getBlock() != original.getBlock()) return;
        boolean newOpen = source.getValue(openProperty);
        Direction facing = original.getValue(facingProperty);
        BlockPos pairPos = null;
        for (Direction candidateDirection : Direction.Plane.HORIZONTAL) {
            BlockPos candidatePos = pos.relative(candidateDirection);
            if (validHingeless(original, level.getBlockState(candidatePos), facingProperty)) {
                if (pairPos != null) return;
                pairPos = candidatePos;
            }
        }
        if (pairPos == null) return;
        BlockState pair = level.getBlockState(pairPos);
        level.setBlock(pairPos, pair.setValue(openProperty, newOpen), 10);
        if (waterlogged && pair.hasProperty(BlockStateProperties.WATERLOGGED) && pair.getValue(BlockStateProperties.WATERLOGGED))
            level.scheduleTick(pairPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        level.gameEvent(player, newOpen ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pairPos);
    }

    private static boolean validDoorPair(BlockState original, BlockState pair, DoorHingeSide hinge, BlockState upper) {
        if (pair.getBlock() != original.getBlock() || !pair.hasProperty(DoorBlock.HALF)) return false;
        if (pair.getValue(DoorBlock.HALF) != DoubleBlockHalf.LOWER) return false;
        if (pair.getValue(DoorBlock.FACING) != original.getValue(DoorBlock.FACING)) return false;
        if (pair.getValue(DoorBlock.HINGE) == hinge) return false;
        return upper.getBlock() == pair.getBlock() && upper.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER
                && upper.getValue(DoorBlock.FACING) == pair.getValue(DoorBlock.FACING)
                && upper.getValue(DoorBlock.HINGE) == pair.getValue(DoorBlock.HINGE);
    }

    private static boolean validHingeless(BlockState original, BlockState candidate,
                                           net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.core.Direction> facingProperty) {
        return candidate.getBlock() == original.getBlock() && candidate.getValue(facingProperty) == original.getValue(facingProperty);
    }

    private static void setDoorOpen(Level level, BlockPos base, BlockState lower, boolean open) {
        BlockState upper = level.getBlockState(base.above());
        if (upper.getBlock() != lower.getBlock() || upper.getValue(DoorBlock.HALF) != DoubleBlockHalf.UPPER) return;
        // Updating only one half is the vanilla behavior. DoorBlock's updateShape copies OPEN
        // to the other half; writing a stale upper state afterwards would undo the change.
        level.setBlock(base, lower.setValue(DoorBlock.OPEN, open), 10);
    }

    private DoubleDoorSupport() {}
}
