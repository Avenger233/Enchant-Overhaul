package com.avenger233.enchantoverhaul.config;

import net.minecraftforge.common.ForgeConfigSpec;

/** Server-authoritative rules for enchanting offer rerolls. */
public final class ServerConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue ALLOW_REROLL;
    public static final ForgeConfigSpec.IntValue REROLL_COOLDOWN_TICKS;
    public static final ForgeConfigSpec.IntValue REROLL_LEVEL_COST;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("reroll");
        ALLOW_REROLL = builder.comment("Allow players to reroll enchanting-table offers.")
                .define("allowReroll", true);
        REROLL_COOLDOWN_TICKS = builder.comment("Minimum time between rerolls per player, in ticks (20 ticks = 1 second).")
                .defineInRange("rerollCooldownTicks", 20, 0, 1200);
        REROLL_LEVEL_COST = builder.comment("Experience levels charged per reroll; 0 is free. Creative players are never charged.")
                .defineInRange("rerollLevelCost", 0, 0, Integer.MAX_VALUE);
        builder.pop();
        SPEC = builder.build();
    }

    private ServerConfig() {}
}
