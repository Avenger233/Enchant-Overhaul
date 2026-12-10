package com.avenger233.enchantoverhaul.fabric;

import com.avenger233.enchantoverhaul.config.ClientConfig;
import com.avenger233.enchantoverhaul.client.ClientServerRules;
import com.avenger233.enchantoverhaul.config.ServerConfig;
import com.avenger233.enchantoverhaul.network.SetRerollCostPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class FabricConfigScreen extends Screen {
    private final Screen parent;
    private int page;
    private record Option(String key, Supplier<String> value, Runnable change) {}

    public FabricConfigScreen(Screen parent) {
        super(Component.translatable("enchantoverhaul.configuration.screen.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        drawPage();
    }

    private void drawPage() {
        clearWidgets();
        int cx = width / 2, w = Math.min(420, width - 32), left = cx - w / 2;
        int tabWidth = w / 4;
        addRenderableWidget(Button.builder(Component.translatable("enchantoverhaul.configuration.screen.tab.tooltip"), b -> selectPage(0)).bounds(left, 35, tabWidth - 2, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("enchantoverhaul.configuration.screen.tab.table"), b -> selectPage(1)).bounds(left + tabWidth, 35, tabWidth - 2, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("enchantoverhaul.configuration.screen.tab.display"), b -> selectPage(2)).bounds(left + 2 * tabWidth, 35, tabWidth - 2, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("enchantoverhaul.configuration.screen.tab.server"), b -> selectPage(3)).bounds(left + 3 * tabWidth, 35, w - 3 * tabWidth, 20).build());

        int y = 68;
        for (Option option : options()) {
            String label = Component.translatable(option.key()).getString() + " : " + option.value().get();
            addRenderableWidget(Button.builder(Component.literal(label), b -> {
                option.change().run();
                ClientConfig.save();
                drawPage();
            }).bounds(left, y, w, 22).build());
            y += 25;
        }
        if (page == 3 && minecraft.getConnection() != null) ClientPlayNetworking.send(new SetRerollCostPayload(0, true));
        if (page == 3) addRerollCostControls(left, w);
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> minecraft.setScreen(parent)).bounds(cx - 100, height - 32, 200, 20).build());
    }

    private void selectPage(int selected) {
        page = selected;
        drawPage();
    }

    private List<Option> options() {
        List<Option> out = new ArrayList<>();
        if (page == 0) {
            toggle(out, "tooltip.enableEnchantedItemDetails", () -> ClientConfig.ENABLE_ENCHANTED_ITEM_DETAILS, v -> ClientConfig.ENABLE_ENCHANTED_ITEM_DETAILS = v);
            toggle(out, "tooltip.showDescription", () -> ClientConfig.SHOW_DESCRIPTION, v -> ClientConfig.SHOW_DESCRIPTION = v);
            toggle(out, "tooltip.showCurrentLevel", () -> ClientConfig.SHOW_CURRENT_LEVEL, v -> ClientConfig.SHOW_CURRENT_LEVEL = v);
            toggle(out, "tooltip.showMaxLevel", () -> ClientConfig.SHOW_MAX_LEVEL, v -> ClientConfig.SHOW_MAX_LEVEL = v);
            toggle(out, "tooltip.showId", () -> ClientConfig.SHOW_ID, v -> ClientConfig.SHOW_ID = v);
            toggle(out, "tooltip.showSourceMod", () -> ClientConfig.SHOW_SOURCE, v -> ClientConfig.SHOW_SOURCE = v);
            toggle(out, "tooltip.showCompatibleItemTags", () -> ClientConfig.SHOW_COMPATIBLE_TAGS, v -> ClientConfig.SHOW_COMPATIBLE_TAGS = v);
            toggle(out, "tooltip.shiftOnly", () -> ClientConfig.SHIFT_ONLY, v -> ClientConfig.SHIFT_ONLY = v);
            toggle(out, "tooltip.replaceVanillaEnchantmentLines", () -> ClientConfig.REPLACE_VANILLA_LINES, v -> ClientConfig.REPLACE_VANILLA_LINES = v);
        } else if (page == 1) {
            toggle(out, "enchantingTable.enableEnchantmentTableDetails", () -> ClientConfig.ENABLE_ENCHANTING_TABLE_DETAILS, v -> ClientConfig.ENABLE_ENCHANTING_TABLE_DETAILS = v);
            toggle(out, "enchantingTable.showPossibleEnchantmentsOnHover", () -> ClientConfig.ENCHANTING_TABLE_SHOW_CANDIDATES, v -> ClientConfig.ENCHANTING_TABLE_SHOW_CANDIDATES = v);
            toggle(out, "enchantingTable.showDescriptionInHoverTooltip", () -> ClientConfig.ENCHANTING_TABLE_DESCRIPTIONS, v -> ClientConfig.ENCHANTING_TABLE_DESCRIPTIONS = v);
            toggle(out, "enchantingTable.showBookshelfPowerOnScreen", () -> ClientConfig.ENCHANTING_TABLE_SHOW_BOOKSHELF_POWER, v -> ClientConfig.ENCHANTING_TABLE_SHOW_BOOKSHELF_POWER = v);
            toggle(out, "enchantingTable.showVanillaClue", () -> ClientConfig.ENCHANTING_TABLE_SHOW_VANILLA_CLUE, v -> ClientConfig.ENCHANTING_TABLE_SHOW_VANILLA_CLUE = v);
            toggle(out, "enchantingTable.enableReroll", () -> ClientConfig.ENCHANTING_TABLE_ENABLE_REROLL, v -> ClientConfig.ENCHANTING_TABLE_ENABLE_REROLL = v);
        } else if (page == 2) {
            cycle(out, "enchantingTable.bookshelfPowerFont", () -> ClientConfig.ENCHANTING_TABLE_POWER_FONT, v -> ClientConfig.ENCHANTING_TABLE_POWER_FONT = v, new String[]{"minecraft:default", "minecraft:uniform"});
            out.add(new Option("enchantoverhaul.configuration.enchantingTable.bookshelfPowerFontSize", () -> String.format("%.2f", ClientConfig.ENCHANTING_TABLE_POWER_FONT_SIZE), () -> ClientConfig.ENCHANTING_TABLE_POWER_FONT_SIZE = ClientConfig.ENCHANTING_TABLE_POWER_FONT_SIZE >= 1.5 ? 0.5 : ClientConfig.ENCHANTING_TABLE_POWER_FONT_SIZE + 0.25));
            cycle(out, "enchantingTable.bookshelfPowerColor", () -> ClientConfig.ENCHANTING_TABLE_POWER_COLOR, v -> ClientConfig.ENCHANTING_TABLE_POWER_COLOR = v, new String[]{"#FFFFFF", "#FFFF55", "#55FFFF", "#55FF55", "#FFAA00"});
            out.add(new Option("enchantoverhaul.configuration.enchantingTable.bookshelfPowerX", () -> Integer.toString(ClientConfig.ENCHANTING_TABLE_POWER_X), () -> ClientConfig.ENCHANTING_TABLE_POWER_X = ClientConfig.ENCHANTING_TABLE_POWER_X >= 160 ? 20 : ClientConfig.ENCHANTING_TABLE_POWER_X + 10));
            out.add(new Option("enchantoverhaul.configuration.enchantingTable.bookshelfPowerY", () -> Integer.toString(ClientConfig.ENCHANTING_TABLE_POWER_Y), () -> ClientConfig.ENCHANTING_TABLE_POWER_Y = ClientConfig.ENCHANTING_TABLE_POWER_Y >= 14 ? 0 : ClientConfig.ENCHANTING_TABLE_POWER_Y + 2));
        }
        return out;
    }

    private void addRerollCostControls(int left, int rowWidth) {
        int y = 165;
        EditBox input = new EditBox(font, left, y, 112, 20, Component.translatable("enchantoverhaul.configuration.screen.server.costInput"));
        input.setMaxLength(10);
        input.setFilter(value -> value.isEmpty() || value.length() <= 10 && value.chars().allMatch(Character::isDigit));
        input.setValue(Integer.toString(minecraft.getConnection() != null && ClientServerRules.known() ? ClientServerRules.cost() : ServerConfig.rerollLevelCost()));
        input.setResponder(value -> {
            try {
                applyRerollCost(Integer.parseInt(value));
                input.setTextColor(EditBox.DEFAULT_TEXT_COLOR);
            } catch (NumberFormatException exception) {
                input.setTextColor(0xFFFF5555);
            }
        });
        input.setTooltip(Tooltip.create(Component.translatable("enchantoverhaul.configuration.screen.server.costInput.tooltip")));
        addRenderableWidget(input);
        addRenderableWidget(new RerollCostSlider(left + 120, y, rowWidth - 120,
                Math.min(ServerConfig.rerollLevelCost(), 100), cost -> {
                    applyRerollCost(cost);
                    input.setValue(Integer.toString(cost));
                }));
    }
    private void applyRerollCost(int cost) {
        if (minecraft.getConnection() != null) ClientPlayNetworking.send(new SetRerollCostPayload(cost, false));
        else ServerConfig.setRerollLevelCost(cost);
    }

    private static final class RerollCostSlider extends AbstractSliderButton {
        private final java.util.function.IntConsumer onChange;

        private RerollCostSlider(int x, int y, int width, int initial, java.util.function.IntConsumer onChange) {
            super(x, y, width, 20, Component.empty(), initial / 100.0);
            this.onChange = onChange;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable("enchantoverhaul.configuration.screen.server.costSlider", Math.round((float) (value * 100))));
        }

        @Override
        protected void applyValue() {
            onChange.accept(Math.round((float) (value * 100)));
        }
    }

    private static void toggle(List<Option> out, String key, Supplier<Boolean> get, java.util.function.Consumer<Boolean> set) {
        out.add(new Option("enchantoverhaul.configuration." + key,
                () -> Component.translatable(get.get() ? "options.on" : "options.off").getString(),
                () -> set.accept(!get.get())));
    }

    private static void cycle(List<Option> out, String key, Supplier<String> get, java.util.function.Consumer<String> set, String[] values) {
        out.add(new Option("enchantoverhaul.configuration." + key, get, () -> {
            int index = java.util.Arrays.asList(values).indexOf(get.get());
            set.accept(values[(index + 1) % values.length]);
        }));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        if (page == 3) drawServerRules(graphics);
    }

    private void drawServerRules(GuiGraphics graphics) {
        int center = width / 2, y = 82;
        graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.title"), center, y, 0xFFFFFF);
        y += 25;
        if (minecraft.getConnection() != null && ClientServerRules.known()) {
            graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.enabled", Component.translatable(ClientServerRules.enabled() ? "options.on" : "options.off")), center, y, 0xDDDDDD);
        } else {
            graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.enabled", Component.translatable(ServerConfig.allowReroll() ? "options.on" : "options.off")), center, y, 0xDDDDDD);
        }
        y += 20;
        graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.cooldown", minecraft.getConnection() != null && ClientServerRules.known() ? ClientServerRules.cooldown() : ServerConfig.rerollCooldownTicks()), center, y, 0xDDDDDD);
        y += 20;
        graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.cost", minecraft.getConnection() != null && ClientServerRules.known() ? ClientServerRules.cost() : ServerConfig.rerollLevelCost()), center, y, 0xDDDDDD);
        if (minecraft.getConnection() != null && !ClientServerRules.known()) {
            graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.loading"), center, y, 0xAAAAAA);
        } else if (minecraft.getConnection() != null && !ClientServerRules.accepted()) {
            graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.opRequired"), center, y, 0xFF5555);
        }
        graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.costControls"), center, y, 0xDDDDDD);
        y += 35;
        graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.creativeFree"), center, y, 0x55FF55);
        y += 22;
        graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.defaults"), center, y, 0xAAAAAA);
        y += 20;
        graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.authoritative"), center, y, 0xAAAAAA);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
