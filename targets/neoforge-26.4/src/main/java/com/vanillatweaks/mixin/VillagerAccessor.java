package com.vanillatweaks.mixin;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
@Mixin(Villager.class)
public interface VillagerAccessor {
    @Invoker("updateTrades") void vanillatweaks$updateTrades(net.minecraft.server.level.ServerLevel level);
}
