package com.avenger233.enchantoverhaul;

/** Server-authoritative reroll rules. */
public record RerollRules(boolean enabled, int cooldownTicks, int levelCost) {
    public static final RerollRules DEFAULT = new RerollRules(true, 20, 0);
}
