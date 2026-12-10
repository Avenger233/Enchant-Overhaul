package com.avenger233.enchantoverhaul.client;

import com.avenger233.enchantoverhaul.config.ClientConfig;
import com.avenger233.enchantoverhaul.config.ServerConfig;
import com.avenger233.enchantoverhaul.client.ClientServerRules;
import com.avenger233.enchantoverhaul.network.NetworkEvents;
import com.avenger233.enchantoverhaul.network.SetRerollCostPayload;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class ForgeConfigScreen extends Screen {
    private final Screen parent;
    private int page;
    private record Option(String key, Supplier<String> value, Runnable change) {}

    public ForgeConfigScreen(Screen parent) {
        super(Component.translatable("enchantoverhaul.configuration.screen.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = width / 2, rowWidth = Math.min(420, width - 32), left = cx - rowWidth / 2;
        int tabWidth = rowWidth / 4;
        addRenderableWidget(Button.builder(Component.translatable("enchantoverhaul.configuration.screen.tab.tooltip"), b -> selectPage(0)).bounds(left, 35, tabWidth - 2, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("enchantoverhaul.configuration.screen.tab.table"), b -> selectPage(1)).bounds(left + tabWidth, 35, tabWidth - 2, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("enchantoverhaul.configuration.screen.tab.display"), b -> selectPage(2)).bounds(left + 2 * tabWidth, 35, tabWidth - 2, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("enchantoverhaul.configuration.screen.tab.server"), b -> selectPage(3)).bounds(left + 3 * tabWidth, 35, rowWidth - 3 * tabWidth, 20).build());

        int y = 68;
        for (Option option : options()) {
            String text = Component.translatable(option.key()).getString() + " : " + option.value().get();
            addRenderableWidget(Button.builder(Component.literal(text), b -> {
                option.change().run();
                ClientConfig.SPEC.save();
                selectPage(page);
            }).bounds(left, y, rowWidth, 22).build());
            y += 25;
        }
        if (page == 3) {
            if (minecraft.getConnection() != null) NetworkEvents.CHANNEL.send(new SetRerollCostPayload(0, true), PacketDistributor.SERVER.noArg());
            addRerollCostControls(left, rowWidth);
        }
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> minecraft.setScreen(parent)).bounds(cx - 100, height - 32, 200, 20).build());
    }

    private void selectPage(int selected) {
        page = selected;
        clearWidgets();
        init();
    }

    private List<Option> options() {
        List<Option> out = new ArrayList<>();
        if (page == 0) {
            toggle(out, "enableEnchantedItemDetails", ClientConfig.ENABLE_ENCHANTED_ITEM_DETAILS);
            toggle(out, "showDescription", ClientConfig.SHOW_DESCRIPTION);
            toggle(out, "showCurrentLevel", ClientConfig.SHOW_CURRENT_LEVEL);
            toggle(out, "showMaxLevel", ClientConfig.SHOW_MAX_LEVEL);
            toggle(out, "showId", ClientConfig.SHOW_ID);
            toggle(out, "showSourceMod", ClientConfig.SHOW_SOURCE);
            toggle(out, "showCompatibleItemTags", ClientConfig.SHOW_COMPATIBLE_TAGS);
            toggle(out, "shiftOnly", ClientConfig.SHIFT_ONLY);
            toggle(out, "replaceVanillaEnchantmentLines", ClientConfig.REPLACE_VANILLA_LINES);
        } else if (page == 1) {
            toggle(out, "enableEnchantmentTableDetails", ClientConfig.ENABLE_ENCHANTING_TABLE_DETAILS);
            toggle(out, "showPossibleEnchantmentsOnHover", ClientConfig.ENCHANTING_TABLE_SHOW_CANDIDATES);
            toggle(out, "showDescriptionInHoverTooltip", ClientConfig.ENCHANTING_TABLE_DESCRIPTIONS);
            toggle(out, "showBookshelfPowerOnScreen", ClientConfig.ENCHANTING_TABLE_SHOW_BOOKSHELF_POWER);
            toggle(out, "showVanillaClue", ClientConfig.ENCHANTING_TABLE_SHOW_VANILLA_CLUE);
            toggle(out, "enableReroll", ClientConfig.ENCHANTING_TABLE_ENABLE_REROLL);
        } else if (page == 2) {
            cycle(out, "bookshelfPowerFont", () -> ClientConfig.ENCHANTING_TABLE_POWER_FONT.get(), new String[]{"minecraft:default", "minecraft:uniform"}, v -> ClientConfig.ENCHANTING_TABLE_POWER_FONT.set(v));
            out.add(new Option("enchantoverhaul.configuration.enchantingTable.bookshelfPowerFontSize", () -> String.format("%.1f", ClientConfig.ENCHANTING_TABLE_POWER_FONT_SIZE.get()), () -> ClientConfig.ENCHANTING_TABLE_POWER_FONT_SIZE.set(ClientConfig.ENCHANTING_TABLE_POWER_FONT_SIZE.get() >= 1.5 ? 0.5 : ClientConfig.ENCHANTING_TABLE_POWER_FONT_SIZE.get() + 0.25)));
            cycle(out, "bookshelfPowerColor", () -> ClientConfig.ENCHANTING_TABLE_POWER_COLOR.get(), new String[]{"#FFFFFF", "#FFFF55", "#55FFFF", "#55FF55", "#FFAA00"}, v -> ClientConfig.ENCHANTING_TABLE_POWER_COLOR.set(v));
            out.add(new Option("enchantoverhaul.configuration.enchantingTable.bookshelfPowerX", () -> Integer.toString(ClientConfig.ENCHANTING_TABLE_POWER_X.get()), () -> ClientConfig.ENCHANTING_TABLE_POWER_X.set(ClientConfig.ENCHANTING_TABLE_POWER_X.get() >= 160 ? 20 : ClientConfig.ENCHANTING_TABLE_POWER_X.get() + 10)));
            out.add(new Option("enchantoverhaul.configuration.enchantingTable.bookshelfPowerY", () -> Integer.toString(ClientConfig.ENCHANTING_TABLE_POWER_Y.get()), () -> ClientConfig.ENCHANTING_TABLE_POWER_Y.set(ClientConfig.ENCHANTING_TABLE_POWER_Y.get() >= 14 ? 0 : ClientConfig.ENCHANTING_TABLE_POWER_Y.get() + 2)));
        }
        return out;
    }

    private void addRerollCostControls(int left, int rowWidth) {
        int y = 165;
        EditBox input = new EditBox(font, left, y, 112, 20, Component.translatable("enchantoverhaul.configuration.screen.server.costInput"));
        input.setMaxLength(10);
        input.setFilter(value -> value.isEmpty() || value.length() <= 10 && value.chars().allMatch(Character::isDigit));
        input.setValue(Integer.toString(minecraft.getConnection() != null && ClientServerRules.known() ? ClientServerRules.cost() : ServerConfig.REROLL_LEVEL_COST.get()));
        input.setResponder(value -> {
            try {
                int cost = Integer.parseInt(value);
                input.setTextColor(EditBox.DEFAULT_TEXT_COLOR);
                applyRerollCost(cost);
            } catch (NumberFormatException exception) {
                input.setTextColor(0xFFFF5555);
            }
        });
        input.setTooltip(Tooltip.create(Component.translatable("enchantoverhaul.configuration.screen.server.costInput.tooltip")));
        addRenderableWidget(input);
        addRenderableWidget(new RerollCostSlider(left + 120, y, rowWidth - 120,
                Math.min(minecraft.getConnection() != null && ClientServerRules.known() ? ClientServerRules.cost() : ServerConfig.REROLL_LEVEL_COST.get(), 100), cost -> {
                    applyRerollCost(cost);
                    input.setValue(Integer.toString(cost));
                }));
    }

    private void applyRerollCost(int cost) {
        if (minecraft.getConnection() != null) {
            NetworkEvents.CHANNEL.send(new SetRerollCostPayload(cost, false), PacketDistributor.SERVER.noArg());
        } else {
            ServerConfig.REROLL_LEVEL_COST.set(cost);
            ServerConfig.SPEC.save();
        }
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

    private static void toggle(List<Option> out, String name, ForgeConfigSpec.BooleanValue value) {
        String section = name.startsWith("enableEnchantmentTable") || name.startsWith("showPossible")
                || name.startsWith("showDescriptionInHover") || name.startsWith("showBookshelf")
                || name.startsWith("showVanilla") || name.equals("enableReroll") ? "enchantingTable." : "tooltip.";
        out.add(new Option("enchantoverhaul.configuration." + section + name,
                () -> value.get() ? Component.translatable("options.on").getString() : Component.translatable("options.off").getString(),
                () -> value.set(!value.get())));
    }

    private static void cycle(List<Option> out, String key, Supplier<String> getter, String[] choices, java.util.function.Consumer<String> setter) {
        out.add(new Option("enchantoverhaul.configuration.enchantingTable." + key, getter, () -> {
            int index = java.util.Arrays.asList(choices).indexOf(getter.get());
            setter.accept(choices[(index + 1) % choices.length]);
        }));
    }

    @Override
    public void render(net.minecraft.client.gui.GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        if (page == 3) drawServerRules(graphics);
    }

    private void drawServerRules(net.minecraft.client.gui.GuiGraphics graphics) {
        int center = width / 2, y = 82;
        graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.title"), center, y, 0xFFFFFF);
        y += 25;
        boolean remote = minecraft.getConnection() != null;
        if (remote && ClientServerRules.known()) {
            graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.enabled", Component.translatable(ClientServerRules.enabled() ? "options.on" : "options.off")), center, y, 0xDDDDDD);
            y += 20;
            graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.cooldown", ClientServerRules.cooldown()), center, y, 0xDDDDDD);
            y += 20;
            graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.cost", ClientServerRules.cost()), center, y, 0xDDDDDD);
            y += 10;
            if (!ClientServerRules.accepted()) graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.opRequired"), center, y, 0xFF5555);
        } else if (remote) {
            graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.loading"), center, y, 0xAAAAAA);
        } else {
            graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.enabled", Component.translatable(ServerConfig.ALLOW_REROLL.get() ? "options.on" : "options.off")), center, y, 0xDDDDDD);
            y += 20;
            graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.cooldown", ServerConfig.REROLL_COOLDOWN_TICKS.get()), center, y, 0xDDDDDD);
            y += 20;
            graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.cost", ServerConfig.REROLL_LEVEL_COST.get()), center, y, 0xDDDDDD);
        }
        y += 40;
        graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.costControls"), center, y, 0xDDDDDD);
        y += 35;
        graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.creativeFree"), center, y, 0x55FF55);
        y += 22;
        graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.defaults"), center, y, 0xAAAAAA);
        y += 20;
        graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.authoritative"), center, y, 0xAAAAAA);
    }

    @Override public void onClose() { minecraft.setScreen(parent); }
}
