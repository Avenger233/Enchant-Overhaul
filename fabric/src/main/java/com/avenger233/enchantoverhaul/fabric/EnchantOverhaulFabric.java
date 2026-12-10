package com.avenger233.enchantoverhaul.fabric;

import com.avenger233.enchantoverhaul.config.ServerConfig;
import com.avenger233.enchantoverhaul.network.RerollEnchantingOffersHandler;
import com.avenger233.enchantoverhaul.network.RerollEnchantingOffersPayload;
import com.avenger233.enchantoverhaul.network.SetRerollCostHandler;
import com.avenger233.enchantoverhaul.network.SetRerollCostPayload;
import com.avenger233.enchantoverhaul.network.ServerRerollRulesPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public final class EnchantOverhaulFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        ServerConfig.load();
        PayloadTypeRegistry.playC2S().register(RerollEnchantingOffersPayload.TYPE, RerollEnchantingOffersPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SetRerollCostPayload.TYPE, SetRerollCostPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(ServerRerollRulesPayload.TYPE, ServerRerollRulesPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(RerollEnchantingOffersPayload.TYPE,
                (payload, context) -> context.server().execute(() -> RerollEnchantingOffersHandler.handle(context.player())));
        ServerPlayNetworking.registerGlobalReceiver(SetRerollCostPayload.TYPE,
                (payload, context) -> context.server().execute(() -> SetRerollCostHandler.handle(context.player(), payload)));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                RerollEnchantingOffersHandler.clearCooldown(handler.player.getUUID()));
    }
}
