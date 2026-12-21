package com.vanillatweaks.mount;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.config.ServerConfig;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = VanillaTweaks.MOD_ID)
public final class HorsePassengerHandler {
    @SubscribeEvent
    public static void collectNearbyVillager(EntityTickEvent.Post event) {
        if (!ServerConfig.MOUNT_IMPROVEMENTS.get() || !ServerConfig.HORSE_DOUBLE_RIDING.get()
                || !(event.getEntity() instanceof AbstractHorse horse) || horse.level().isClientSide()
                || horse.tickCount % 5 != 0 || horse.getPassengers().size() != 1
                || !(horse.getFirstPassenger() instanceof Player)) return;

        horse.level().getEntitiesOfClass(Villager.class, horse.getBoundingBox().inflate(0.35),
                        villager -> villager.isAlive() && !villager.isPassenger() && !villager.isSleeping())
                .stream().findFirst().ifPresent(villager -> villager.startRiding(horse));
    }

    private HorsePassengerHandler() {}
}
