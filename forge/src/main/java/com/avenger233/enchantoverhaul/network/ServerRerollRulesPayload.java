package com.avenger233.enchantoverhaul.network;

public record ServerRerollRulesPayload(boolean enabled, int cooldownTicks, int levelCost, boolean accepted) { }
