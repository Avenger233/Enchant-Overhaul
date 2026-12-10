package com.avenger233.enchantoverhaul;

import com.avenger233.enchantoverhaul.config.ClientConfig;
import com.avenger233.enchantoverhaul.config.ServerConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

/** Common entrypoint. Client features work alone; rerolls additionally need the mod on the server. */
@Mod(EnchantOverhaul.MOD_ID)
public final class EnchantOverhaul {
    public static final String MOD_ID = "enchantoverhaul";

    public EnchantOverhaul(ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        container.registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);
    }
}
