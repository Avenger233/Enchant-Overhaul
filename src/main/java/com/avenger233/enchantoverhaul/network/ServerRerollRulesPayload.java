package com.avenger233.enchantoverhaul.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ServerRerollRulesPayload(boolean enabled, int cooldownTicks, int levelCost, boolean accepted) implements CustomPacketPayload {
    public static final Type<ServerRerollRulesPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("enchantoverhaul", "server_reroll_rules"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ServerRerollRulesPayload> STREAM_CODEC = StreamCodec.of(
            (buffer, payload) -> { buffer.writeBoolean(payload.enabled()); buffer.writeVarInt(payload.cooldownTicks()); buffer.writeVarInt(payload.levelCost()); buffer.writeBoolean(payload.accepted()); },
            buffer -> new ServerRerollRulesPayload(buffer.readBoolean(), buffer.readVarInt(), buffer.readVarInt(), buffer.readBoolean()));
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
