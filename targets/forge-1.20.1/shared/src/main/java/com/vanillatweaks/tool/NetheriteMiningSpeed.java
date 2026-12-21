package com.vanillatweaks.tool;
import com.vanillatweaks.config.StartupConfig;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.state.BlockState;
public final class NetheriteMiningSpeed {
    public static float speed(ItemStack stack,BlockState state,float vanilla){
        if(StartupConfig.NETHERITE_GOLD_MINING_SPEED.get() && vanilla>1F &&
           (stack.is(Items.NETHERITE_PICKAXE)||stack.is(Items.NETHERITE_AXE)||stack.is(Items.NETHERITE_SHOVEL)||stack.is(Items.NETHERITE_HOE)))return Tiers.GOLD.getSpeed();
        return vanilla;
    }
}
