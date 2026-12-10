package com.avenger233.enchantoverhaul.network;

import com.avenger233.enchantoverhaul.config.ServerConfig;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class SetRerollCostHandler {
    private SetRerollCostHandler() {}
    public static void handle(ServerPlayer player, SetRerollCostPayload request) {
        boolean accepted = request.queryOnly();
        if (!request.queryOnly()) {
            if (!player.hasPermissions(2)) player.sendSystemMessage(Component.translatable("enchantoverhaul.configuration.screen.server.opRequired"));
            else if (request.levelCost() >= 0) {
                ServerConfig.setRerollLevelCost(request.levelCost());
                accepted = true;
            }
        }
        ServerPlayNetworking.send(player, new ServerRerollRulesPayload(ServerConfig.allowReroll(), ServerConfig.rerollCooldownTicks(), ServerConfig.rerollLevelCost(), accepted));
    }
}
