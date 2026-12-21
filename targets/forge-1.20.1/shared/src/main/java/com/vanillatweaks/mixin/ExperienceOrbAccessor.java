package com.vanillatweaks.mixin;

import net.minecraft.world.entity.ExperienceOrb;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ExperienceOrb.class)
public interface ExperienceOrbAccessor {
    @Accessor("value") int vanillatweaks$getValue();
    @Accessor("value") void vanillatweaks$setValue(int value);
}
