package com.vanillatweaks.trim;

import com.vanillatweaks.VanillaTweaks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = VanillaTweaks.MOD_ID)
public final class TrimPickupHandler {
    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 5 != 0
                || !TrimRules.material(TrimMaterials.COPPER)) return;
        int tier = TrimSynergyManager.get(player).materialTier(TrimMaterials.COPPER);
        if (tier == 0) return;
        double bonus = tier == 2 ? 2.0 : 1.0;
        AABB area = player.getBoundingBox().inflate(1.5 + bonus);
        for (ItemEntity item : player.level().getEntitiesOfClass(ItemEntity.class, area, e -> e.isAlive() && !e.hasPickUpDelay()))
            attract(player, item.position().add(0, .15, 0), item);
        for (ExperienceOrb orb : player.level().getEntitiesOfClass(ExperienceOrb.class, area, e -> e.isAlive()))
            attract(player, orb.position(), orb);
    }

    private static void attract(ServerPlayer player, Vec3 source, net.minecraft.world.entity.Entity entity) {
        Vec3 target = player.position().add(0, .6, 0);
        if (player.level().clip(new ClipContext(source, target, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, player)).getType() != HitResult.Type.MISS) return;
        Vec3 direction = target.subtract(source);
        if (direction.lengthSqr() > .01) entity.setDeltaMovement(entity.getDeltaMovement().add(direction.normalize().scale(.08)));
    }
    private TrimPickupHandler() {}
}
