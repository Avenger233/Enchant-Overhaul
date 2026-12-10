package com.avenger233.enchantoverhaul.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client request to reroll the offers in its currently-open enchanting table. */
public record RerollEnchantingOffersPayload() implements CustomPacketPayload {
    public static final Type<RerollEnchantingOffersPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath("enchantoverhaul", "reroll_enchanting_offers"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RerollEnchantingOffersPayload> STREAM_CODEC =
            StreamCodec.unit(new RerollEnchantingOffersPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
