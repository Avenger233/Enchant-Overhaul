package com.avenger233.enchantoverhaul.network;

import com.avenger233.enchantoverhaul.EnchantOverhaul;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(modid = EnchantOverhaul.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class NetworkEvents {
    private NetworkEvents() {}

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("2").optional();
        registrar.playToServer(RerollEnchantingOffersPayload.TYPE, RerollEnchantingOffersPayload.STREAM_CODEC,
                (payload, context) -> {
                    if (context.player() instanceof net.minecraft.server.level.ServerPlayer player) {
                        RerollEnchantingOffersHandler.handle(player);
                    }
                });
        registrar.playToServer(SetRerollCostPayload.TYPE, SetRerollCostPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof net.minecraft.server.level.ServerPlayer player) {
                        SetRerollCostHandler.handle(player, payload);
                    }
                }));
        registrar.playToClient(ServerRerollRulesPayload.TYPE, ServerRerollRulesPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (net.neoforged.fml.loading.FMLEnvironment.dist == Dist.CLIENT) {
                        com.avenger233.enchantoverhaul.client.ClientServerRules.update(payload.enabled(), payload.cooldownTicks(), payload.levelCost(), payload.accepted());
                    }
                }));
    }
}
