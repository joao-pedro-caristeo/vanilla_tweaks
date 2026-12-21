package com.vanillatweaks.compat;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import java.util.*;
/** Reflection keeps Curios and Trinkets optional. */
public final class CuriosBundleTotemSupport {
    public static List<ItemStack> equipped(LivingEntity entity){
        List<ItemStack> result=new ArrayList<>();
        try {
            Class<?> api=Class.forName("top.theillusivec4.curios.api.CuriosApi");
            Object optional=api.getMethod("getCuriosInventory",LivingEntity.class).invoke(null,entity);
            Object handler=optional instanceof Optional<?> o?o.orElse(null):optional.getClass().getMethod("orElse",Object.class).invoke(optional,new Object[]{null});
            if(handler!=null){
                Object equipped=handler.getClass().getMethod("getEquippedCurios").invoke(handler);
                int count=(int)equipped.getClass().getMethod("getSlots").invoke(equipped);
                for(int i=0;i<count;i++)result.add((ItemStack)equipped.getClass().getMethod("getStackInSlot",int.class).invoke(equipped,i));
            }
        } catch(ReflectiveOperationException|LinkageError ignored){}
        try {
            Class<?> api=Class.forName("dev.emi.trinkets.api.TrinketsApi");
            Object component=((Optional<?>)api.getMethod("getTrinketComponent",LivingEntity.class).invoke(null,entity)).orElse(null);
            if(component!=null){
                Object equipped=component.getClass().getMethod("getAllEquipped").invoke(component);
                for(Object pair:(Iterable<?>)equipped){Object value;try{value=pair.getClass().getMethod("getRight").invoke(pair);}catch(NoSuchMethodException ignored){value=pair.getClass().getMethod("getSecond").invoke(pair);}if(value instanceof ItemStack stack)result.add(stack);}
            }
        } catch(ReflectiveOperationException|LinkageError ignored){}
        try {
            Class<?> api=Class.forName("io.wispforest.accessories.api.AccessoriesCapability");
            Object capability=api.getMethod("get",LivingEntity.class).invoke(null,entity);
            if(capability instanceof Optional<?> optional)capability=optional.orElse(null);
            if(capability!=null){
                Object equipped=capability.getClass().getMethod("getAllEquipped").invoke(capability);
                if(equipped instanceof Iterable<?> entries)for(Object entry:entries){
                    if(entry instanceof ItemStack stack)result.add(stack);
                    else for(String accessor:new String[]{"stack","getStack","getSecond"})try{
                        Object value=entry.getClass().getMethod(accessor).invoke(entry);
                        if(value instanceof ItemStack stack){result.add(stack);break;}
                    }catch(NoSuchMethodException ignored){}
                }
            }
        } catch(ReflectiveOperationException|LinkageError ignored){}
        return result;
    }
}
