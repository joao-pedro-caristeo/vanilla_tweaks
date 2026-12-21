package com.vanillatweaks.legacy;
import java.util.UUID;
import java.nio.charset.StandardCharsets;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.*;
public final class Attributes1201 {
 public static UUID key(ResourceLocation id){return UUID.nameUUIDFromBytes(id.toString().getBytes(StandardCharsets.UTF_8));}
 public static AttributeModifier modifier(ResourceLocation id,double amount,AttributeModifier.Operation op){return new AttributeModifier(key(id),id.toString(),amount,op);}
 public static void transientModifier(AttributeInstance attr,ResourceLocation id,double amount,AttributeModifier.Operation op){attr.removeModifier(key(id));attr.addTransientModifier(modifier(id,amount,op));}
 public static void permanentModifier(AttributeInstance attr,ResourceLocation id,double amount,AttributeModifier.Operation op){attr.removeModifier(key(id));attr.addPermanentModifier(modifier(id,amount,op));}
}
