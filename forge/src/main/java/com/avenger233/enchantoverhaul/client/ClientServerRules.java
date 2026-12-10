package com.avenger233.enchantoverhaul.client;

public final class ClientServerRules {
    private static boolean enabled = true, known, accepted = true;
    private static int cooldown = 20, cost;
    private ClientServerRules() {}
    public static void update(boolean allow, int ticks, int levels, boolean ok) { enabled=allow; cooldown=ticks; cost=levels; accepted=ok; known=true; }
    public static boolean known() { return known; }
    public static boolean enabled() { return enabled; }
    public static int cooldown() { return cooldown; }
    public static int cost() { return cost; }
    public static boolean accepted() { return accepted; }
}
