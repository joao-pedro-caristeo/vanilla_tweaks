package com.vanillatweaks.trim;

import com.vanillatweaks.VanillaTweaks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@EventBusSubscriber(modid = VanillaTweaks.MOD_ID)
public final class TrimOreDetectionHandler {
    private record Marker(Entity entity, long expires) {}
    private static final List<Marker> MARKERS = new ArrayList<>();

    @SubscribeEvent
    public static void breakOre(net.neoforged.neoforge.event.level.block.BreakBlockEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player) || !(event.getLevel() instanceof ServerLevel level)
                || !TrimRules.material(TrimMaterials.QUARTZ)) return;
        int tier = TrimSynergyManager.get(player).materialTier(TrimMaterials.QUARTZ);
        if (tier == 0 || player.getRandom().nextFloat() >= (tier == 2 ? .30F : .15F)) return;
        BlockState origin = event.getState();
        List<TagKey<Block>> groups = origin.getBlock().builtInRegistryHolder().tags().filter(tag -> tag.location().getNamespace().equals(VanillaTweaks.MOD_ID)
                && tag.location().getPath().startsWith("quartz_groups/")).toList();
        if (groups.isEmpty()) return;
        int range = tier == 2 ? 6 : 4;
        int analyzed = 0;
        BlockPos center = event.getPos();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-range, -range, -range), center.offset(range, range, range))) {
            if (++analyzed > 2197 || pos.equals(center) || center.distSqr(pos) > range * range || !level.hasChunkAt(pos)) continue;
            BlockState candidate = level.getBlockState(pos);
            if (groups.stream().noneMatch(candidate::is)) continue;
            Display.BlockDisplay marker = new Display.BlockDisplay(net.minecraft.world.entity.EntityTypes.BLOCK_DISPLAY, level);
            CompoundTag data = new CompoundTag();
            data.put("block_state", NbtUtils.writeBlockState(candidate));
            marker.load(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess(), data));
            marker.setPos(pos.getX(), pos.getY(), pos.getZ());
            marker.setGlowingTag(true);
            marker.setNoGravity(true);
            if (level.addFreshEntity(marker)) MARKERS.add(new Marker(marker, level.getGameTime() + 160));
        }
    }

    @SubscribeEvent
    public static void cleanup(ServerTickEvent.Post event) {
        Iterator<Marker> iterator = MARKERS.iterator();
        while (iterator.hasNext()) {
            Marker marker = iterator.next();
            if (!marker.entity.isAlive() || marker.entity.level().getGameTime() >= marker.expires) {
                marker.entity.discard();
                iterator.remove();
            }
        }
    }
    private TrimOreDetectionHandler() {}
}
