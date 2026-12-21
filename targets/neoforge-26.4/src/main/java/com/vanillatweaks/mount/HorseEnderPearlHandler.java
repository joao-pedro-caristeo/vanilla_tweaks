package com.vanillatweaks.mount;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;


import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.config.ServerConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;



import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = VanillaTweaks.MOD_ID)
public final class HorseEnderPearlHandler {
    private static final Map<UUID, AbstractHorse> THROWN_FROM_HORSE = new HashMap<>();
    private static final Map<UUID, PendingRemount> PENDING_REMOUNTS = new HashMap<>();

    @SubscribeEvent
    public static void rememberMountedThrow(EntityJoinLevelEvent event) {
        if (!ServerConfig.MOUNT_IMPROVEMENTS.get() || !ServerConfig.HORSE_ENDER_PEARL_TELEPORT.get()
                || event.getLevel().isClientSide() || !(event.getEntity() instanceof ThrownEnderpearl pearl)
                || !(pearl.getOwner() instanceof ServerPlayer player) || !(player.getVehicle() instanceof AbstractHorse horse)) return;
        THROWN_FROM_HORSE.put(pearl.getUUID(), horse);
    }

    @SubscribeEvent
    public static void moveHorseToPearl(EntityTeleportEvent.EnderPearl event) {
        AbstractHorse horse = THROWN_FROM_HORSE.remove(event.getPearlEntity().getUUID());
        if (horse == null || !horse.isAlive() || horse.level() != event.getPlayer().level()) return;
        horse.teleportTo(event.getTargetX(), event.getTargetY(), event.getTargetZ());
        PENDING_REMOUNTS.put(event.getPlayer().getUUID(), new PendingRemount(event.getPlayer(), horse, 2));
    }

    @SubscribeEvent
    public static void forgetDiscardedPearl(EntityLeaveLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof ThrownEnderpearl pearl) {
            THROWN_FROM_HORSE.remove(pearl.getUUID());
        }
    }

    @SubscribeEvent
    public static void remountAfterVanillaTeleport(ServerTickEvent.Post event) {
        Iterator<PendingRemount> iterator = PENDING_REMOUNTS.values().iterator();
        while (iterator.hasNext()) {
            PendingRemount pending = iterator.next();
            if (pending.ticksLeft > 0) {
                pending.ticksLeft--;
                continue;
            }
            if (pending.player.isAlive() && pending.horse.isAlive()
                    && pending.player.level() == pending.horse.level()) pending.player.startRiding(pending.horse, true, true);
            iterator.remove();
        }
    }

    private static final class PendingRemount {
        private final ServerPlayer player;
        private final AbstractHorse horse;
        private int ticksLeft;

        private PendingRemount(ServerPlayer player, AbstractHorse horse, int ticksLeft) {
            this.player = player;
            this.horse = horse;
            this.ticksLeft = ticksLeft;
        }
    }

    private HorseEnderPearlHandler() {}
}
