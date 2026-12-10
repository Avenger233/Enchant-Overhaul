package com.avenger233.enchantoverhaul.client;

import com.avenger233.enchantoverhaul.config.ServerConfig;
import com.avenger233.enchantoverhaul.network.SetRerollCostPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.fml.ModContainer;

public final class NeoForgeRerollRulesScreen extends Screen {
    private final ModContainer container;
    private final Screen parent;
    private EditBox costInput;
    private final boolean remote;

    public NeoForgeRerollRulesScreen(ModContainer container, Screen parent) {
        super(Component.translatable("enchantoverhaul.configuration.screen.server.title"));
        this.container = container;
        this.parent = parent;
        this.remote = Minecraft.getInstance().getConnection() != null;
    }

    @Override
    protected void init() {
        int center = width / 2;
        int initial = remote && ClientServerRules.known() ? ClientServerRules.levelCost() : ServerConfig.REROLL_LEVEL_COST.get();
        costInput = new EditBox(font, center - 145, 130, 95, 20, Component.translatable("enchantoverhaul.configuration.screen.server.costInput"));
        costInput.setMaxLength(10);
        costInput.setFilter(value -> value.isEmpty() || value.length() <= 10 && value.chars().allMatch(Character::isDigit));
        costInput.setValue(Integer.toString(initial));
        costInput.setTooltip(Tooltip.create(Component.translatable("enchantoverhaul.configuration.screen.server.costInput.tooltip")));
        addRenderableWidget(costInput);
        addRenderableWidget(new CostSlider(center - 40, 130, 185, Math.min(initial, 100), value -> {
            costInput.setValue(Integer.toString(value));
            submit(value);
        }));
        addRenderableWidget(Button.builder(Component.translatable("enchantoverhaul.configuration.screen.server.apply"), button -> {
            try {
                submit(Math.max(0, Integer.parseInt(costInput.getValue())));
            } catch (NumberFormatException ignored) {
                costInput.setTextColor(0xFFFF5555);
            }
        }).bounds(center - 100, 160, 200, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("enchantoverhaul.configuration.screen.server.otherSettings"), button ->
                minecraft.setScreen(new ConfigurationScreen(container, this))).bounds(center - 100, height - 58, 200, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> minecraft.setScreen(parent)).bounds(center - 100, height - 32, 200, 20).build());
        if (remote) PacketDistributor.sendToServer(new SetRerollCostPayload(0, true));
    }

    private void submit(int value) {
        if (remote) PacketDistributor.sendToServer(new SetRerollCostPayload(value, false));
        else {
            ServerConfig.REROLL_LEVEL_COST.set(value);
            ServerConfig.SPEC.save();
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        int center = width / 2, y = 70;
        graphics.drawCenteredString(font, getTitle(), center, 45, 0xFFFFFF);
        if (remote) {
            if (ClientServerRules.known()) {
                graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.enabled", Component.translatable(ClientServerRules.enabled() ? "options.on" : "options.off")), center, y, 0xDDDDDD);
                y += 18;
                graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.cooldown", ClientServerRules.cooldownTicks()), center, y, 0xDDDDDD);
                y += 18;
                graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.cost", ClientServerRules.levelCost()), center, y, 0xDDDDDD);
                y += 18;
                if (!ClientServerRules.lastRequestAccepted()) graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.opRequired"), center, y, 0xFF5555);
            } else {
                graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.loading"), center, y, 0xAAAAAA);
            }
        } else {
            graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.defaults"), center, y, 0xAAAAAA);
        }
        graphics.drawCenteredString(font, Component.translatable("enchantoverhaul.configuration.screen.server.creativeFree"), center, height - 82, 0x55FF55);
    }

    private static final class CostSlider extends AbstractSliderButton {
        private final java.util.function.IntConsumer apply;
        private CostSlider(int x, int y, int width, int initial, java.util.function.IntConsumer apply) {
            super(x, y, width, 20, Component.empty(), initial / 100.0);
            this.apply = apply;
            updateMessage();
        }
        @Override protected void updateMessage() {
            setMessage(Component.translatable("enchantoverhaul.configuration.screen.server.costSlider", Math.round((float)(value * 100))));
        }
        @Override protected void applyValue() { apply.accept(Math.round((float)(value * 100))); }
    }
}
