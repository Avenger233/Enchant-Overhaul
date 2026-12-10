package com.avenger233.enchantoverhaul.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** Loaded only when the optional Mod Menu mod is installed. */
public final class EnchantOverhaulModMenu implements ModMenuApi {
    @Override public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return FabricConfigScreen::new;
    }
}
