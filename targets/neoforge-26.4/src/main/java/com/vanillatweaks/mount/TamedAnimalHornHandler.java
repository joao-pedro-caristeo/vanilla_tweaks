package com.vanillatweaks.mount;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;


import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.config.ServerConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.Items;



import java.util.UUID;

@EventBusSubscriber(modid = VanillaTweaks.MOD_ID)
public final class TamedAnimalHornHandler {
    @SubscribeEvent
    public static void onHornStarted(LivingEntityUseItemEvent.Start event) {
        if (!ServerConfig.MOUNT_IMPROVEMENTS.get() || !ServerConfig.TAMED_ANIMAL_HORN_GLOW.get()
                || !event.getItem().is(Items.GOAT_HORN) || !(event.getEntity() instanceof ServerPlayer player)
                || !(player.level() instanceof ServerLevel level)) return;

        int range = ServerConfig.TAMED_ANIMAL_HORN_RANGE.get();
        UUID owner = player.getUUID();
        for (Animal animal : level.getEntitiesOfClass(Animal.class, player.getBoundingBox().inflate(range), candidate ->
                candidate instanceof OwnableEntity ownable && ownable.getOwnerReference() != null && owner.equals(ownable.getOwnerReference().getUUID())
                        && candidate.distanceToSqr(player) <= (double) range * range)) {
            animal.addEffect(new MobEffectInstance(MobEffects.GLOWING,
                    ServerConfig.TAMED_ANIMAL_HORN_GLOW_TICKS.get(), 0, false, false, true));
        }
    }

    private TamedAnimalHornHandler() {}
}
