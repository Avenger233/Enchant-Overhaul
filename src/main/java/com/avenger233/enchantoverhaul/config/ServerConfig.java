package com.avenger233.enchantoverhaul.config;

import com.avenger233.enchantoverhaul.RerollRules;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Per-world server rules; NeoForge synchronizes this file to connected clients. */
public final class ServerConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ALLOW_REROLL;
    public static final ModConfigSpec.IntValue REROLL_COOLDOWN_TICKS;
    public static final ModConfigSpec.IntValue REROLL_LEVEL_COST;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.comment("Server-side rules for rerolling enchanting-table offers.")
                .translation("enchantoverhaul.configuration.reroll")
                .push("reroll");
        ALLOW_REROLL = b.comment("Allow players to reroll enchanting-table offers.")
                .translation("enchantoverhaul.configuration.reroll.allowReroll")
                .define("allowReroll", true);
        REROLL_COOLDOWN_TICKS = b.comment("Minimum time between two rerolls of one player, in ticks (20 ticks = 1 second).")
                .translation("enchantoverhaul.configuration.reroll.rerollCooldownTicks")
                .defineInRange("rerollCooldownTicks", 20, 0, 1200);
        REROLL_LEVEL_COST = b.comment("Experience levels charged per reroll; 0 makes rerolls free. Creative players are never charged.")
                .translation("enchantoverhaul.configuration.reroll.rerollLevelCost")
                .defineInRange("rerollLevelCost", 0, 0, Integer.MAX_VALUE);
        b.pop();
        SPEC = b.build();
    }

    private ServerConfig() {}

    /** Current rules, or defaults when no server config is loaded (e.g. on a client of a server without this mod). */
    public static RerollRules rules() {
        if (!SPEC.isLoaded()) return RerollRules.DEFAULT;
        return new RerollRules(ALLOW_REROLL.get(), REROLL_COOLDOWN_TICKS.get(), REROLL_LEVEL_COST.get());
    }
}
