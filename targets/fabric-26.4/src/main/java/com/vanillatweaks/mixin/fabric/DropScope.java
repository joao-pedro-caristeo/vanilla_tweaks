package com.vanillatweaks.mixin.fabric;
import net.minecraft.world.entity.LivingEntity;
final class DropScope {static final ThreadLocal<LivingEntity> DYING=new ThreadLocal<>();}