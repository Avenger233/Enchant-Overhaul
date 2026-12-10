package com.avenger233.enchantoverhaul.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ClientConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue SHOW_DESCRIPTION;
    public static final ForgeConfigSpec.BooleanValue SHOW_CURRENT_LEVEL;
    public static final ForgeConfigSpec.BooleanValue SHOW_MAX_LEVEL;
    public static final ForgeConfigSpec.BooleanValue SHOW_ID;
    public static final ForgeConfigSpec.BooleanValue SHOW_SOURCE;
    public static final ForgeConfigSpec.BooleanValue SHOW_COMPATIBLE_TAGS;
    public static final ForgeConfigSpec.BooleanValue ENABLE_ENCHANTED_ITEM_DETAILS;
    public static final ForgeConfigSpec.BooleanValue SHIFT_ONLY;
    public static final ForgeConfigSpec.BooleanValue REPLACE_VANILLA_LINES;
    public static final ForgeConfigSpec.BooleanValue ENABLE_ENCHANTING_TABLE_DETAILS;
    public static final ForgeConfigSpec.BooleanValue ENCHANTING_TABLE_SHOW_CANDIDATES;
    public static final ForgeConfigSpec.BooleanValue ENCHANTING_TABLE_DESCRIPTIONS;
    public static final ForgeConfigSpec.BooleanValue ENCHANTING_TABLE_SHOW_BOOKSHELF_POWER;
    public static final ForgeConfigSpec.ConfigValue<String> ENCHANTING_TABLE_POWER_FONT;
    public static final ForgeConfigSpec.DoubleValue ENCHANTING_TABLE_POWER_FONT_SIZE;
    public static final ForgeConfigSpec.ConfigValue<String> ENCHANTING_TABLE_POWER_COLOR;
    public static final ForgeConfigSpec.IntValue ENCHANTING_TABLE_POWER_X;
    public static final ForgeConfigSpec.IntValue ENCHANTING_TABLE_POWER_Y;
    public static final ForgeConfigSpec.BooleanValue ENCHANTING_TABLE_SHOW_VANILLA_CLUE;
    public static final ForgeConfigSpec.BooleanValue ENCHANTING_TABLE_ENABLE_REROLL;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.comment("Additional enchanted-item tooltip settings.")
                .translation("enchantoverhaul.configuration.tooltip")
                .push("tooltip");
        ENABLE_ENCHANTED_ITEM_DETAILS = b.comment("Master switch for enchanted item and book details.")
                .translation("enchantoverhaul.configuration.tooltip.enableEnchantedItemDetails")
                .define("enableEnchantedItemDetails", true);
        SHOW_DESCRIPTION = b.comment("Show a localized enchantment description.")
                .translation("enchantoverhaul.configuration.tooltip.showDescription")
                .define("showDescription", true);
        SHOW_CURRENT_LEVEL = b.comment("Show the current enchantment level.")
                .translation("enchantoverhaul.configuration.tooltip.showCurrentLevel")
                .define("showCurrentLevel", true);
        SHOW_MAX_LEVEL = b.comment("Show the maximum enchantment level.")
                .translation("enchantoverhaul.configuration.tooltip.showMaxLevel")
                .define("showMaxLevel", true);
        SHOW_ID = b.comment("Show the enchantment registry identifier.")
                .translation("enchantoverhaul.configuration.tooltip.showId")
                .define("showId", false);
        SHOW_SOURCE = b.comment("Show the source mod name.")
                .translation("enchantoverhaul.configuration.tooltip.showSourceMod")
                .define("showSourceMod", false);
        SHOW_COMPATIBLE_TAGS = b.comment("Show supported item tags.")
                .translation("enchantoverhaul.configuration.tooltip.showCompatibleItemTags")
                .define("showCompatibleItemTags", false);
        SHIFT_ONLY = b.comment("Show additional details only while holding Shift.")
                .translation("enchantoverhaul.configuration.tooltip.shiftOnly")
                .define("shiftOnly", false);
        REPLACE_VANILLA_LINES = b.comment("Replace vanilla enchantment name lines in item tooltips.")
                .translation("enchantoverhaul.configuration.tooltip.replaceVanillaEnchantmentLines")
                .define("replaceVanillaEnchantmentLines", true);
        b.pop();

        b.comment("Additional enchanting-table presentation and offer settings.")
                .translation("enchantoverhaul.configuration.enchantingTable")
                .push("enchantingTable");
        ENABLE_ENCHANTING_TABLE_DETAILS = b.comment("Master switch for additional enchanting-table details.")
                .translation("enchantoverhaul.configuration.enchantingTable.enableEnchantmentTableDetails")
                .define("enableEnchantmentTableDetails", true);
        ENCHANTING_TABLE_SHOW_CANDIDATES = b.comment("List possible enchantments in the native offer hover tooltip.")
                .translation("enchantoverhaul.configuration.enchantingTable.showPossibleEnchantmentsOnHover")
                .define("showPossibleEnchantmentsOnHover", true);
        ENCHANTING_TABLE_DESCRIPTIONS = b.comment("Show localized descriptions for possible enchantments.")
                .translation("enchantoverhaul.configuration.enchantingTable.showDescriptionInHoverTooltip")
                .define("showDescriptionInHoverTooltip", true);
        ENCHANTING_TABLE_SHOW_BOOKSHELF_POWER = b.comment("Show effective nearby bookshelf power directly on the enchanting-table screen.")
                .translation("enchantoverhaul.configuration.enchantingTable.showBookshelfPowerOnScreen")
                .define("showBookshelfPowerOnScreen", true);
        ENCHANTING_TABLE_POWER_FONT = b.comment("Font resource location for the bookshelf-power label, e.g. minecraft:default or minecraft:uniform.")
                .translation("enchantoverhaul.configuration.enchantingTable.bookshelfPowerFont")
                .define("bookshelfPowerFont", "minecraft:default", value -> value instanceof String font && net.minecraft.resources.ResourceLocation.tryParse(font) != null);
        ENCHANTING_TABLE_POWER_FONT_SIZE = b.comment("Relative font size for the bookshelf-power label.")
                .translation("enchantoverhaul.configuration.enchantingTable.bookshelfPowerFontSize")
                .defineInRange("bookshelfPowerFontSize", 1.0D, 0.5D, 1.5D);
        ENCHANTING_TABLE_POWER_COLOR = b.comment("Hex color for the bookshelf-power label, in #RRGGBB format.")
                .translation("enchantoverhaul.configuration.enchantingTable.bookshelfPowerColor")
                .define("bookshelfPowerColor", "#FFFFFF", value -> value instanceof String color && color.matches("#[0-9A-Fa-f]{6}"));
        ENCHANTING_TABLE_POWER_X = b.comment("Horizontal center of the bookshelf-power label, in GUI pixels from the panel's left edge; default is centered.")
                .translation("enchantoverhaul.configuration.enchantingTable.bookshelfPowerX")
                .defineInRange("bookshelfPowerX", 88, 6, 170);
        ENCHANTING_TABLE_POWER_Y = b.comment("Top position of the bookshelf-power label in GUI pixels; it is clamped to the header margin so it stays inside the panel.")
                .translation("enchantoverhaul.configuration.enchantingTable.bookshelfPowerY")
                .defineInRange("bookshelfPowerY", 3, 0, 14);
        ENCHANTING_TABLE_SHOW_VANILLA_CLUE = b.comment("Show the vanilla single-enchantment clue in offer hover tooltips.")
                .translation("enchantoverhaul.configuration.enchantingTable.showVanillaClue")
                .define("showVanillaClue", false);
        ENCHANTING_TABLE_ENABLE_REROLL = b.comment("Show a button to reroll enchanting offers; requires the mod on the server.")
                .translation("enchantoverhaul.configuration.enchantingTable.enableReroll")
                .define("enableReroll", true);
        b.pop();

        SPEC = b.build();
    }

    private ClientConfig() {}
}
