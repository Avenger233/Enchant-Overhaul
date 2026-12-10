package com.avenger233.enchantoverhaul.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client query/update for server-side reroll cost. */
public record SetRerollCostPayload(int levelCost, boolean queryOnly) implements CustomPacketPayload {
    public static final Type<SetRerollCostPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("enchantoverhaul", "set_reroll_cost"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SetRerollCostPayload> STREAM_CODEC = StreamCodec.of(
            (buffer, payload) -> { buffer.writeVarInt(payload.levelCost()); buffer.writeBoolean(payload.queryOnly()); },
            buffer -> new SetRerollCostPayload(buffer.readVarInt(), buffer.readBoolean()));
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
