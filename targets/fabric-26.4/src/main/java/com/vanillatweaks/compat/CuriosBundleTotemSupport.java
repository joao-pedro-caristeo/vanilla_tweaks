package com.vanillatweaks.compat;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import java.util.*;
/** Optional accessory slots on Fabric. Only live equipped stacks are returned. */
public final class CuriosBundleTotemSupport {
    public record EquippedSlots(List<ItemStack> stacks) {
        public int getSlots(){return stacks.size();}
        public ItemStack getStackInSlot(int slot){return stacks.get(slot);}
    }
    public static Optional<EquippedSlots> getEquippedCurios(LivingEntity entity){
        var stacks=new ArrayList<ItemStack>();
        if(FabricLoader.getInstance().isModLoaded("trinkets")){
            try {
                var api=Class.forName("dev.emi.trinkets.api.TrinketsApi");
                var component=(Optional<?>)api.getMethod("getTrinketComponent",LivingEntity.class).invoke(null,entity);
                if(component.isPresent()) collect(component.get(),stacks);
            } catch(ReflectiveOperationException|LinkageError ignored){}
        }
        if(FabricLoader.getInstance().isModLoaded("accessories")){
            try {
                var api=Class.forName("io.wispforest.accessories.api.AccessoriesCapability");
                Object capability=api.getMethod("get",LivingEntity.class).invoke(null,entity);
                if(capability instanceof Optional<?> opt) capability=opt.orElse(null);
                if(capability!=null) collect(capability,stacks);
            } catch(ReflectiveOperationException|LinkageError ignored){}
        }
        return stacks.isEmpty()?Optional.empty():Optional.of(new EquippedSlots(stacks));
    }
    private static void collect(Object inventory,List<ItemStack> stacks) throws ReflectiveOperationException {
        Object equipped=inventory.getClass().getMethod("getAllEquipped").invoke(inventory);
        if(equipped instanceof Iterable<?> entries) for(Object entry:entries){
            for(String name:new String[]{"getSecond","stack","getStack"}){
                try{
                    Object value=entry.getClass().getMethod(name).invoke(entry);
                    if(value instanceof ItemStack stack){stacks.add(stack);break;}
                }catch(NoSuchMethodException ignored){}
            }
        }
    }
}