package com.vanillatweaks.mount;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.config.ServerConfig;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import com.vanillatweaks.fabric.Events.EntityTickEvent;

public final class HorsePassengerHandler {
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
