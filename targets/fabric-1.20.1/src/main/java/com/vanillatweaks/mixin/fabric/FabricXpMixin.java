package com.vanillatweaks.mixin.fabric;
import com.vanillatweaks.legacy.Events;
import com.vanillatweaks.trim.TrimExperienceHandler;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ExperienceOrb.class)
public abstract class FabricXpMixin {
 @Inject(method="playerTouch",at=@At("HEAD"))
 private void vt$pickup(Player p,CallbackInfo ci){if(!p.level().isClientSide&&p.takeXpDelay==0)TrimExperienceHandler.xp(new Events.PlayerXpEvent.PickupXp(p,(ExperienceOrb)(Object)this));}
}
