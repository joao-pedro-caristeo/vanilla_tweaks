package com.vanillatweaks.autotool;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.config.ServerConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.HashSet;
import java.util.Set;

@EventBusSubscriber(modid=VanillaTweaks.MOD_ID)
public final class AutoToolSwapManager {
    private static final String MODE="vanillatweaks.auto_tool_mode";
    private record Temporary(int source,int selected,ItemStack tool,ItemStack displaced){}
    private static final Map<UUID,Temporary> TEMPORARY=new HashMap<>();
    private static final Set<UUID> OVERRIDE=new HashSet<>();
    public static void setOverride(ServerPlayer player,boolean disabled){if(disabled)OVERRIDE.add(player.getUUID());else OVERRIDE.remove(player.getUUID());}
    public static AutoToolMode mode(ServerPlayer p){try{return AutoToolMode.valueOf(p.getPersistentData().getStringOr(MODE, ""));}catch(Exception e){return AutoToolMode.OFF;}}
    public static void cycle(ServerPlayer p){
        AutoToolMode next=mode(p).next(); if(next==AutoToolMode.INVENTORY&&!ServerConfig.AUTO_TOOL_INVENTORY_MODE.get())next=AutoToolMode.OFF;
        p.getPersistentData().putString(MODE,next.name());
        p.sendOverlayMessage(Component.translatable("message.vanillatweaks.auto_tool."+next.name().toLowerCase()));
    }
    @SubscribeEvent public static void click(PlayerInteractEvent.LeftClickBlock event){
        if(!(event.getEntity() instanceof ServerPlayer player)||!ServerConfig.UNIFIED_ENCHANTMENTS.get()||!ServerConfig.AUTO_TOOL_SWAP.get())return;
        // Changing the selected slot makes the client emit ABORT for the original first hit.
        // Restoring here would undo the automatic swap before mining can restart.
        if(event.getAction()!=PlayerInteractEvent.LeftClickBlock.Action.START)return;
        restore(player);
        AutoToolMode mode=mode(player); if(mode==AutoToolMode.OFF||OVERRIDE.contains(player.getUUID())||player.isSpectator()||player.isUsingItem())return;
        BlockState state=player.level().getBlockState(event.getPos());
        Inventory inv=player.getInventory(); int limit=mode==AutoToolMode.HOTBAR?9:36; int selected=inv.getSelectedSlot(),best=selected; double bestScore=score(inv.getItem(selected),state,true);
        for(int i=0;i<limit;i++){double score=score(inv.getItem(i),state,i<9);if(score>bestScore){bestScore=score;best=i;}}
        if(best==selected||bestScore<=1)return;
        if(best<9){inv.setSelectedSlot(best);player.connection.send(new ClientboundSetHeldSlotPacket(best));}
        else{
            ItemStack tool=inv.getItem(best),displaced=inv.getItem(selected);
            inv.setItem(selected,tool);inv.setItem(best,displaced);TEMPORARY.put(player.getUUID(),new Temporary(best,selected,tool,displaced));
            player.inventoryMenu.broadcastChanges();
        }
    }
    @SubscribeEvent public static void blockBroken(net.neoforged.neoforge.event.level.block.BreakBlockEvent event){
        if(event.getPlayer() instanceof ServerPlayer player)restore(player);
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event){
        if(event.getEntity() instanceof ServerPlayer player){restore(player);OVERRIDE.remove(player.getUUID());}
    }
    private static double score(ItemStack stack,BlockState state,boolean hotbar){
        if(stack.isEmpty())return 0; float speed=stack.getDestroySpeed(state); boolean correct=stack.isCorrectToolForDrops(state);
        if(speed<=1&&!correct)return 0;
        double durability=stack.isDamageableItem()?(double)(stack.getMaxDamage()-stack.getDamageValue())/stack.getMaxDamage():1;
        double safe=durability*100>ServerConfig.AUTO_TOOL_MINIMUM_DURABILITY.get()?10000:0;
        return (correct?100000:0)+safe+speed*100+(hotbar?10:0);
    }
    public static void restore(ServerPlayer player){
        Temporary t=TEMPORARY.remove(player.getUUID());if(t==null)return;Inventory inv=player.getInventory();
        if(inv.getItem(t.selected)==t.tool&&inv.getItem(t.source)==t.displaced){inv.setItem(t.source,t.tool);inv.setItem(t.selected,t.displaced);player.inventoryMenu.broadcastChanges();}
    }
    private AutoToolSwapManager(){}
}
