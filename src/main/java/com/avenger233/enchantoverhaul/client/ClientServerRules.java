package com.avenger233.enchantoverhaul.client;

public final class ClientServerRules {
    private static volatile boolean enabled = true;
    private static volatile int cooldownTicks = 20;
    private static volatile int levelCost;
    private static volatile boolean known;
    private static volatile boolean lastRequestAccepted = true;

    private ClientServerRules() {}

    public static void update(boolean enabledValue, int cooldownValue, int costValue, boolean accepted) {
        enabled = enabledValue;
        cooldownTicks = cooldownValue;
        levelCost = costValue;
        known = true;
        lastRequestAccepted = accepted;
    }

    public static boolean known() { return known; }
    public static boolean enabled() { return enabled; }
    public static int cooldownTicks() { return cooldownTicks; }
    public static int levelCost() { return levelCost; }
    public static boolean lastRequestAccepted() { return lastRequestAccepted; }
}
