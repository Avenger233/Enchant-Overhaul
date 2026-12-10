package com.avenger233.enchantoverhaul.config;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Server-authoritative reroll rules stored separately from client presentation settings. */
public final class ServerConfig {
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("enchantoverhaul-fabric-server.json");
    private static boolean allowReroll = true;
    private static int rerollCooldownTicks = 20;
    private static int rerollLevelCost = 0;

    private ServerConfig() {}

    public static synchronized void load() {
        if (!Files.exists(PATH)) {
            saveCurrent();
            return;
        }
        try {
            JsonObject json = JsonParser.parseString(Files.readString(PATH)).getAsJsonObject();
            allowReroll = readBoolean(json, "allowReroll", true);
            rerollCooldownTicks = readInt(json, "rerollCooldownTicks", 20, 0, 1200);
            rerollLevelCost = readInt(json, "rerollLevelCost", 0, 0, Integer.MAX_VALUE);
        } catch (Exception exception) {
            System.err.println("[Enchant Overhaul] Could not read server config " + PATH + ": " + exception.getMessage());
        }
    }

    public static boolean allowReroll() {
        return allowReroll;
    }

    public static int rerollCooldownTicks() {
        return rerollCooldownTicks;
    }

    public static int rerollLevelCost() {
        return rerollLevelCost;
    }

    public static synchronized void setRerollLevelCost(int value) {
        rerollLevelCost = Math.max(0, value);
        saveCurrent();
    }

    private static boolean readBoolean(JsonObject json, String key, boolean fallback) {
        try {
            return json.has(key) ? json.get(key).getAsBoolean() : fallback;
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }

    private static int readInt(JsonObject json, String key, int fallback, int minimum, int maximum) {
        try {
            return json.has(key) ? Math.max(minimum, Math.min(maximum, json.get(key).getAsInt())) : fallback;
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }

    private static void saveCurrent() {
        JsonObject json = new JsonObject();
        json.addProperty("allowReroll", allowReroll);
        json.addProperty("rerollCooldownTicks", rerollCooldownTicks);
        json.addProperty("rerollLevelCost", rerollLevelCost);
        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, new GsonBuilder().setPrettyPrinting().create().toJson(json));
        } catch (Exception exception) {
            System.err.println("[Enchant Overhaul] Could not save server config " + PATH + ": " + exception.getMessage());
        }
    }
}
