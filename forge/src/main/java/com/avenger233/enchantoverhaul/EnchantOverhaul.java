package com.avenger233.enchantoverhaul;

import com.avenger233.enchantoverhaul.config.ServerConfig;
import com.avenger233.enchantoverhaul.config.ClientConfig;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod(EnchantOverhaul.MOD_ID)
public final class EnchantOverhaul {
    public static final String MOD_ID = "enchantoverhaul";
    public EnchantOverhaul() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);
        com.avenger233.enchantoverhaul.network.NetworkEvents.register();
    }
}
