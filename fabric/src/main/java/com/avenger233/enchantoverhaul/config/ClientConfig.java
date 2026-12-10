package com.avenger233.enchantoverhaul.config;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

/** JSON-backed client settings, kept independent from loader-specific config APIs. */
public final class ClientConfig {
    private ClientConfig() {}
    public static boolean SHOW_DESCRIPTION=true, SHOW_CURRENT_LEVEL=true, SHOW_MAX_LEVEL=true, SHOW_ID=false, SHOW_SOURCE=false,
            SHOW_COMPATIBLE_TAGS=false, ENABLE_ENCHANTED_ITEM_DETAILS=true, SHIFT_ONLY=false, REPLACE_VANILLA_LINES=true,
            ENABLE_ENCHANTING_TABLE_DETAILS=true, ENCHANTING_TABLE_SHOW_CANDIDATES=true, ENCHANTING_TABLE_DESCRIPTIONS=true,
            ENCHANTING_TABLE_SHOW_BOOKSHELF_POWER=true, ENCHANTING_TABLE_SHOW_VANILLA_CLUE=false, ENCHANTING_TABLE_ENABLE_REROLL=true;
    public static String ENCHANTING_TABLE_POWER_FONT="minecraft:default", ENCHANTING_TABLE_POWER_COLOR="#FFFFFF";
    public static double ENCHANTING_TABLE_POWER_FONT_SIZE=1.0;
    public static int ENCHANTING_TABLE_POWER_X=88, ENCHANTING_TABLE_POWER_Y=3;

    public static void load() {
        Path path=FabricLoader.getInstance().getConfigDir().resolve("enchantoverhaul-fabric.json");
        try {
            JsonObject json;
            if (Files.exists(path)) json=new GsonBuilder().setPrettyPrinting().create().fromJson(Files.readString(path),JsonObject.class);
            else { json=defaults(); Files.createDirectories(path.getParent()); Files.writeString(path,new GsonBuilder().setPrettyPrinting().create().toJson(json)); }
            if(json==null) return;
            SHOW_DESCRIPTION=bool(json,"showDescription",SHOW_DESCRIPTION); SHOW_CURRENT_LEVEL=bool(json,"showCurrentLevel",SHOW_CURRENT_LEVEL); SHOW_MAX_LEVEL=bool(json,"showMaxLevel",SHOW_MAX_LEVEL);
            SHOW_ID=bool(json,"showId",SHOW_ID); SHOW_SOURCE=bool(json,"showSourceMod",SHOW_SOURCE); SHOW_COMPATIBLE_TAGS=bool(json,"showCompatibleItemTags",SHOW_COMPATIBLE_TAGS);
            ENABLE_ENCHANTED_ITEM_DETAILS=bool(json,"enableEnchantedItemDetails",ENABLE_ENCHANTED_ITEM_DETAILS); SHIFT_ONLY=bool(json,"shiftOnly",SHIFT_ONLY); REPLACE_VANILLA_LINES=bool(json,"replaceVanillaEnchantmentLines",REPLACE_VANILLA_LINES);
            ENABLE_ENCHANTING_TABLE_DETAILS=bool(json,"enableEnchantmentTableDetails",ENABLE_ENCHANTING_TABLE_DETAILS); ENCHANTING_TABLE_SHOW_CANDIDATES=bool(json,"showPossibleEnchantmentsOnHover",ENCHANTING_TABLE_SHOW_CANDIDATES);
            ENCHANTING_TABLE_DESCRIPTIONS=bool(json,"showDescriptionInHoverTooltip",ENCHANTING_TABLE_DESCRIPTIONS); ENCHANTING_TABLE_SHOW_BOOKSHELF_POWER=bool(json,"showBookshelfPowerOnScreen",ENCHANTING_TABLE_SHOW_BOOKSHELF_POWER);
            ENCHANTING_TABLE_SHOW_VANILLA_CLUE=bool(json,"showVanillaClue",ENCHANTING_TABLE_SHOW_VANILLA_CLUE); ENCHANTING_TABLE_ENABLE_REROLL=bool(json,"enableReroll",ENCHANTING_TABLE_ENABLE_REROLL);
            ENCHANTING_TABLE_POWER_FONT=str(json,"bookshelfPowerFont",ENCHANTING_TABLE_POWER_FONT); ENCHANTING_TABLE_POWER_COLOR=str(json,"bookshelfPowerColor",ENCHANTING_TABLE_POWER_COLOR);
            ENCHANTING_TABLE_POWER_FONT_SIZE=number(json,"bookshelfPowerFontSize",ENCHANTING_TABLE_POWER_FONT_SIZE); ENCHANTING_TABLE_POWER_X=integer(json,"bookshelfPowerX",ENCHANTING_TABLE_POWER_X); ENCHANTING_TABLE_POWER_Y=integer(json,"bookshelfPowerY",ENCHANTING_TABLE_POWER_Y);
        } catch(Exception ex) { System.err.println("[Enchant Overhaul] Could not read client config: "+ex.getMessage()); }
    }

    public static void save() {
        Path path=FabricLoader.getInstance().getConfigDir().resolve("enchantoverhaul-fabric.json");
        try {
            JsonObject json=defaults();
            json.addProperty("enableEnchantedItemDetails",ENABLE_ENCHANTED_ITEM_DETAILS); json.addProperty("showDescription",SHOW_DESCRIPTION);
            json.addProperty("showCurrentLevel",SHOW_CURRENT_LEVEL); json.addProperty("showMaxLevel",SHOW_MAX_LEVEL); json.addProperty("showId",SHOW_ID);
            json.addProperty("showSourceMod",SHOW_SOURCE); json.addProperty("showCompatibleItemTags",SHOW_COMPATIBLE_TAGS); json.addProperty("shiftOnly",SHIFT_ONLY);
            json.addProperty("replaceVanillaEnchantmentLines",REPLACE_VANILLA_LINES); json.addProperty("enableEnchantmentTableDetails",ENABLE_ENCHANTING_TABLE_DETAILS);
            json.addProperty("showPossibleEnchantmentsOnHover",ENCHANTING_TABLE_SHOW_CANDIDATES); json.addProperty("showDescriptionInHoverTooltip",ENCHANTING_TABLE_DESCRIPTIONS);
            json.addProperty("showBookshelfPowerOnScreen",ENCHANTING_TABLE_SHOW_BOOKSHELF_POWER); json.addProperty("bookshelfPowerFont",ENCHANTING_TABLE_POWER_FONT);
            json.addProperty("bookshelfPowerFontSize",ENCHANTING_TABLE_POWER_FONT_SIZE); json.addProperty("bookshelfPowerColor",ENCHANTING_TABLE_POWER_COLOR);
            json.addProperty("bookshelfPowerX",ENCHANTING_TABLE_POWER_X); json.addProperty("bookshelfPowerY",ENCHANTING_TABLE_POWER_Y);
            json.addProperty("showVanillaClue",ENCHANTING_TABLE_SHOW_VANILLA_CLUE); json.addProperty("enableReroll",ENCHANTING_TABLE_ENABLE_REROLL);
            Files.createDirectories(path.getParent()); Files.writeString(path,new GsonBuilder().setPrettyPrinting().create().toJson(json));
        } catch(Exception ex) { System.err.println("[Enchant Overhaul] Could not save client config: "+ex.getMessage()); }
    }

    private static JsonObject defaults() {
        JsonObject j=new JsonObject(); j.addProperty("enableEnchantedItemDetails",true); j.addProperty("showDescription",true); j.addProperty("showCurrentLevel",true); j.addProperty("showMaxLevel",true);
        j.addProperty("showId",false); j.addProperty("showSourceMod",false); j.addProperty("showCompatibleItemTags",false); j.addProperty("shiftOnly",false); j.addProperty("replaceVanillaEnchantmentLines",true);
        j.addProperty("enableEnchantmentTableDetails",true); j.addProperty("showPossibleEnchantmentsOnHover",true); j.addProperty("showDescriptionInHoverTooltip",true); j.addProperty("showBookshelfPowerOnScreen",true);
        j.addProperty("bookshelfPowerFont","minecraft:default"); j.addProperty("bookshelfPowerFontSize",1.0); j.addProperty("bookshelfPowerColor","#FFFFFF"); j.addProperty("bookshelfPowerX",88); j.addProperty("bookshelfPowerY",3); j.addProperty("showVanillaClue",false); j.addProperty("enableReroll",true); return j;
    }
    private static boolean bool(JsonObject j,String k,boolean d){return j.has(k)&&j.get(k).isJsonPrimitive()?j.get(k).getAsBoolean():d;}
    private static String str(JsonObject j,String k,String d){return j.has(k)&&j.get(k).isJsonPrimitive()?j.get(k).getAsString():d;}
    private static double number(JsonObject j,String k,double d){try{return j.has(k)?Math.max(.5,Math.min(1.5,j.get(k).getAsDouble())):d;}catch(Exception e){return d;}}
    private static int integer(JsonObject j,String k,int d){try{return j.has(k)?j.get(k).getAsInt():d;}catch(Exception e){return d;}}
}
