package com.vanillatweaks.beacon;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.config.ServerConfig;
import com.vanillatweaks.mixin.MerchantMenuAccessor;
import com.vanillatweaks.mixin.VillagerAccessor;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraftforge.event.network.CustomPayloadEvent.Context;

public record CycleVillagerTradesPayload() implements CustomPacketPayload {
    public static final CycleVillagerTradesPayload INSTANCE = new CycleVillagerTradesPayload();
    public static final Type<CycleVillagerTradesPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(VanillaTweaks.MOD_ID, "cycle_villager_trades"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CycleVillagerTradesPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(CycleVillagerTradesPayload payload, Context context) {
        ServerPlayer player=context.getSender();
        if (!ServerConfig.VILLAGER_TRADE_CYCLING.get() || player == null
                || !(player.containerMenu instanceof MerchantMenu menu)) return;
        var merchant = ((MerchantMenuAccessor) menu).vanillatweaks$getTrader();
        if (!(merchant instanceof Villager villager) || villager.getVillagerXp() != 0) return;
        villager.setOffers(new MerchantOffers());
        ((VillagerAccessor) villager).vanillatweaks$updateTrades(player.level());
        player.sendMerchantOffers(menu.containerId, villager.getOffers(), villager.getVillagerData().level(),
                villager.getVillagerXp(), villager.showProgressBar(), villager.canRestock());
    }
}
