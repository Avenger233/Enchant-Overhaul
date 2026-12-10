package com.avenger233.enchantoverhaul.network;

import com.avenger233.enchantoverhaul.config.ServerConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;

public final class SetRerollCostHandler {
    private SetRerollCostHandler() {}
    public static void handle(ServerPlayer player, SetRerollCostPayload request) {
        boolean accepted = request.queryOnly();
        if (!request.queryOnly()) {
            if (!player.hasPermissions(2)) player.sendSystemMessage(Component.translatable("enchantoverhaul.configuration.screen.server.opRequired"));
            else if (request.levelCost() >= 0) {
                ServerConfig.REROLL_LEVEL_COST.set(request.levelCost());
                ServerConfig.SPEC.save();
                accepted = true;
            }
        }
        NetworkEvents.CHANNEL.send(new ServerRerollRulesPayload(ServerConfig.ALLOW_REROLL.get(), ServerConfig.REROLL_COOLDOWN_TICKS.get(), ServerConfig.REROLL_LEVEL_COST.get(), accepted), PacketDistributor.PLAYER.with(player));
    }
}
