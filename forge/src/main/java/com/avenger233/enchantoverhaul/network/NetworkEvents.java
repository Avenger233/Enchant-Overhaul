package com.avenger233.enchantoverhaul.network;

import com.avenger233.enchantoverhaul.client.ClientServerRules;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.SimpleChannel;

public final class NetworkEvents {
    public static final SimpleChannel CHANNEL = ChannelBuilder.named(ResourceLocation.fromNamespaceAndPath("enchantoverhaul", "main"))
            .networkProtocolVersion(1)
            .acceptedVersions((status, version) -> status == net.minecraftforge.network.Channel.VersionTest.Status.PRESENT && version == 1)
            .simpleChannel();
    private NetworkEvents() {}

    public static void register() {
        CHANNEL.messageBuilder(RerollEnchantingOffersPayload.class, 0, NetworkDirection.PLAY_TO_SERVER)
                .encoder((message, buffer) -> {}).decoder(buffer -> new RerollEnchantingOffersPayload())
                .consumerMainThread((message, context) -> {
                    RerollEnchantingOffersHandler.handle(context.getSender());
                    context.setPacketHandled(true);
                }).add();
        CHANNEL.messageBuilder(SetRerollCostPayload.class, 1, NetworkDirection.PLAY_TO_SERVER)
                .encoder((message, buffer) -> { buffer.writeVarInt(message.levelCost()); buffer.writeBoolean(message.queryOnly()); })
                .decoder(buffer -> new SetRerollCostPayload(buffer.readVarInt(), buffer.readBoolean()))
                .consumerMainThread((message, context) -> {
                    if (context.getSender() != null) SetRerollCostHandler.handle(context.getSender(), message);
                    context.setPacketHandled(true);
                }).add();
        CHANNEL.messageBuilder(ServerRerollRulesPayload.class, 2, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((message, buffer) -> { buffer.writeBoolean(message.enabled()); buffer.writeVarInt(message.cooldownTicks()); buffer.writeVarInt(message.levelCost()); buffer.writeBoolean(message.accepted()); })
                .decoder(buffer -> new ServerRerollRulesPayload(buffer.readBoolean(), buffer.readVarInt(), buffer.readVarInt(), buffer.readBoolean()))
                .consumerMainThread((message, context) -> {
                    ClientServerRules.update(message.enabled(), message.cooldownTicks(), message.levelCost(), message.accepted());
                    context.setPacketHandled(true);
                }).add();
    }
}
