package com.avenger233.enchantoverhaul.network;

import com.avenger233.enchantoverhaul.config.ServerConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

public final class SetRerollCostHandler {
    private SetRerollCostHandler() {}

    public static void handle(ServerPlayer player, SetRerollCostPayload request) {
        boolean accepted = request.queryOnly();
        if (!request.queryOnly()) {
            if (!player.hasPermissions(2)) {
                player.sendSystemMessage(Component.translatable("enchantoverhaul.configuration.screen.server.opRequired"));
            } else if (request.levelCost() >= 0) {
                ServerConfig.REROLL_LEVEL_COST.set(request.levelCost());
                ServerConfig.SPEC.save();
                accepted = true;
            }
        }
        var rules = ServerConfig.rules();
        PacketDistributor.sendToPlayer(player, new ServerRerollRulesPayload(rules.enabled(), rules.cooldownTicks(), rules.levelCost(), accepted));
    }
}
