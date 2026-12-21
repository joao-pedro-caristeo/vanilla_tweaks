package com.vanillatweaks.mixin;

import com.vanillatweaks.trim.TrimRules;
import com.vanillatweaks.trim.TrimSynergyManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(PiglinAi.class)
public abstract class PiglinBarteringMixin {
    @Inject(method = "getBarterResponseItems", at = @At("RETURN"), cancellable = true)
    private static void vanillatweaks$secondBarterRoll(Piglin piglin, CallbackInfoReturnable<List<ItemStack>> cir) {
        var player = piglin.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_PLAYER);
        if (player.isEmpty() || !(player.get() instanceof ServerPlayer serverPlayer)
                || !TrimRules.material(TrimMaterials.GOLD)
                || TrimSynergyManager.get(serverPlayer).materialTier(TrimMaterials.GOLD) != 2
                || piglin.getRandom().nextFloat() >= .10F) return;
        ServerLevel level = (ServerLevel) piglin.level();
        var table = level.getServer().reloadableRegistries().getLootTable(BuiltInLootTables.PIGLIN_BARTERING);
        List<ItemStack> result = new ArrayList<>(cir.getReturnValue());
        result.addAll(table.getRandomItems(new LootParams.Builder(level)
                .withParameter(LootContextParams.THIS_ENTITY, piglin).create(LootContextParamSets.PIGLIN_BARTER)));
        cir.setReturnValue(result);
    }
}
