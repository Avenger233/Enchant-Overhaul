package com.avenger233.enchantoverhaul.client;

import com.mojang.datafixers.util.Either;
import com.avenger233.enchantoverhaul.config.ClientConfig;
import com.avenger233.enchantoverhaul.network.RerollEnchantingOffersPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.client.event.ContainerScreenEvent;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@EventBusSubscriber(modid = "enchantoverhaul", value = Dist.CLIENT)
public final class ClientEvents {
    private static int mouseX;
    private static int mouseY;
    private static final long SHELF_SCAN_INTERVAL_MS = 1000L;
    private static long lastShelfScanMs;
    private static net.minecraft.world.level.Level cachedShelfWorld;
    private static Map<BlockPos, ShelfData> shelfDataByTable = Map.of();
    private record ShelfData(int count, float power) {}

    private ClientEvents() {}

    @SubscribeEvent
    public static void addConfigButton(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof TitleScreen screen)) return;
        int x=(screen.width-200)/2, y=screen.height-34;
        event.addListener(Button.builder(Component.translatable("enchantoverhaul.configuration.screen.open"), b->Minecraft.getInstance().setScreen(new ForgeConfigScreen(screen)))
                .bounds(x,y,200,20).build());
    }

    @SubscribeEvent
    public static void addRerollButton(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof EnchantmentScreen screen) || !ClientConfig.ENCHANTING_TABLE_ENABLE_REROLL.get()) return;
        int x = screen.getGuiLeft() + 60;
        int y = screen.getGuiTop() + 72;
        Button button = Button.builder(Component.translatable("enchantoverhaul.button.reroll"), b ->
                        com.avenger233.enchantoverhaul.network.NetworkEvents.CHANNEL.send(new RerollEnchantingOffersPayload(), net.minecraftforge.network.PacketDistributor.SERVER.noArg()))
                .bounds(x, y, 108, 12)
                .tooltip(Tooltip.create(Component.translatable("enchantoverhaul.button.reroll.tooltip")))
                .build();
        event.addListener(button);
    }

    @SubscribeEvent
    public static void onContainerForeground(ContainerScreenEvent.Render.Foreground event) {
        if (!(event.getContainerScreen() instanceof EnchantmentScreen screen)) return;
        mouseX = event.getMouseX();
        mouseY = event.getMouseY();
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !ClientConfig.ENABLE_ENCHANTING_TABLE_DETAILS.get()) return;
        if (ClientConfig.ENCHANTING_TABLE_SHOW_BOOKSHELF_POWER.get()) {
            drawBookshelfPower(event.getGuiGraphics(), mc);
        }
    }

    @SubscribeEvent
    public static void onOfferTooltipGather(RenderTooltipEvent.GatherComponents event) {
        if (!ClientConfig.ENABLE_ENCHANTING_TABLE_DETAILS.get() || !event.getItemStack().isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (!(mc.screen instanceof EnchantmentScreen screen) || mc.level == null) return;
        EnchantmentMenu menu = screen.getMenu();
        int row = hoveredRow(screen, mouseX, mouseY);
        if (row < 0 || menu.costs[row] <= 0) return;
        List<Either<FormattedText, net.minecraft.world.inventory.tooltip.TooltipComponent>> elements = event.getTooltipElements();
        if (!ClientConfig.ENCHANTING_TABLE_SHOW_VANILLA_CLUE.get()) {
            elements.removeIf(ClientEvents::isVanillaEnchantmentClue);
        }
        if (!ClientConfig.ENCHANTING_TABLE_SHOW_CANDIDATES.get()) return;
        List<EnchantmentInstance> options = getOfferEnchantments(menu, row, mc.level.registryAccess());
        if (options.isEmpty()) return;
        elements.add(Either.left(Component.empty()));
        elements.add(Either.left(Component.translatable("enchantoverhaul.tooltip.offer.candidates", options.size()).withStyle(ChatFormatting.GRAY)));
        for (EnchantmentInstance option : options) {
            Holder<Enchantment> holder = option.enchantment;
            elements.add(Either.left(Enchantment.getFullname(holder, option.level).copy().withStyle(nameColor(holder))));
            if (ClientConfig.ENCHANTING_TABLE_DESCRIPTIONS.get()) {
                findDescription(holder, option.level).ifPresent(description -> elements.add(Either.left(
                        Component.literal("  ❖ ").withStyle(ChatFormatting.DARK_GRAY).append(description.withStyle(ChatFormatting.GRAY)))));
            }
        }
    }

    private static boolean isVanillaEnchantmentClue(Either<FormattedText, net.minecraft.world.inventory.tooltip.TooltipComponent> element) {
        if (element.left().isEmpty()) return false;
        FormattedText text = element.left().get();
        return text instanceof Component component
                && component.getContents() instanceof TranslatableContents translated
                && translated.getKey().equals("container.enchant.clue");
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (!ClientConfig.ENABLE_ENCHANTED_ITEM_DETAILS.get() || event.getEntity() == null || event.getItemStack().isEmpty()) return;
        if (ClientConfig.SHIFT_ONLY.get() && !Screen.hasShiftDown()) return;
        ItemStack stack = event.getItemStack();
        ItemEnchantments active = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        ItemEnchantments stored = stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
        if (active.isEmpty() && stored.isEmpty()) return;
        List<Component> tooltip = event.getToolTip();
        if (ClientConfig.REPLACE_VANILLA_LINES.get()) {
            List<String> names = new ArrayList<>();
            for (var entry : active.entrySet()) names.add(Enchantment.getFullname(entry.getKey(), entry.getIntValue()).getString());
            for (var entry : stored.entrySet()) names.add(Enchantment.getFullname(entry.getKey(), entry.getIntValue()).getString());
            tooltip.removeIf(line -> names.contains(line.getString()));
        }
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("enchantoverhaul.tooltip.header").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        appendEntries(tooltip, active);
        appendEntries(tooltip, stored);
    }

    private static void drawBookshelfPower(GuiGraphics graphics, Minecraft mc) {
        ShelfData data = findNearbyShelfData(mc);
        int power = Math.max(0, Math.min(15, (int)data.power()));
        var fontId = net.minecraft.resources.ResourceLocation.tryParse(ClientConfig.ENCHANTING_TABLE_POWER_FONT.get());
        Style fontStyle = Style.EMPTY.withFont(fontId == null ? Style.DEFAULT_FONT : fontId);
        Component label = Component.translatable("enchantoverhaul.enchanting.power_short", power).withStyle(fontStyle);
        float requestedScale = ClientConfig.ENCHANTING_TABLE_POWER_FONT_SIZE.get().floatValue();
        int color = parseLabelColor(ClientConfig.ENCHANTING_TABLE_POWER_COLOR.get());

        int minX = 6;
        int maxX = 170;
        float fitScale = (maxX - minX) / (float)Math.max(1, mc.font.width(label));
        float scale = Math.max(0.1F, Math.min(requestedScale, fitScale));
        int halfWidth = Math.round(mc.font.width(label) * scale / 2.0F);
        int centerX = Math.max(minX + halfWidth, Math.min(maxX - halfWidth, ClientConfig.ENCHANTING_TABLE_POWER_X.get()));
        int maxY = Math.max(0, 14 - (int)Math.ceil(mc.font.lineHeight * scale));
        int y = Math.max(0, Math.min(maxY, ClientConfig.ENCHANTING_TABLE_POWER_Y.get()));

        graphics.pose().pushPose();
        graphics.pose().translate(centerX, y, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.drawCenteredString(mc.font, label, 0, 0, 0xFF000000 | color);
        graphics.pose().popPose();
    }

    private static int parseLabelColor(String configured) {
        try {
            return Integer.parseInt(configured.substring(1), 16);
        } catch (RuntimeException ignored) {
            return 0xFFFFFF;
        }
    }

    private static void appendEntries(List<Component> out, ItemEnchantments enchantments) {
        for (var entry : enchantments.entrySet()) {
            Holder<Enchantment> holder = entry.getKey();
            int level = entry.getIntValue();
            Enchantment enchantment = holder.value();
            out.add(Enchantment.getFullname(holder, level).copy().withStyle(nameColor(holder)));
            if (ClientConfig.SHOW_DESCRIPTION.get()) findDescription(holder, level).ifPresent(description -> out.add(
                    Component.literal("  ❖ ").withStyle(ChatFormatting.DARK_GRAY).append(description.copy().withStyle(ChatFormatting.GRAY))));
            if (ClientConfig.SHOW_CURRENT_LEVEL.get() || ClientConfig.SHOW_MAX_LEVEL.get()) {
                MutableComponent line = Component.literal("  ").append(Component.translatable("enchantoverhaul.tooltip.level").withStyle(ChatFormatting.DARK_GRAY));
                if (ClientConfig.SHOW_CURRENT_LEVEL.get()) line.append(Component.literal(Integer.toString(level)).withStyle(ChatFormatting.GRAY));
                if (ClientConfig.SHOW_CURRENT_LEVEL.get() && ClientConfig.SHOW_MAX_LEVEL.get()) line.append(Component.literal(" / ").withStyle(ChatFormatting.DARK_GRAY));
                if (ClientConfig.SHOW_MAX_LEVEL.get()) line.append(Component.literal(Integer.toString(enchantment.getMaxLevel())).withStyle(ChatFormatting.GRAY));
                out.add(line);
            }
            ResourceLocation id = holder.unwrapKey().map(key -> key.location()).orElse(null);
            if (id != null && ClientConfig.SHOW_ID.get()) out.add(metaLine("enchantoverhaul.tooltip.id", id.toString()));
            if (id != null && ClientConfig.SHOW_SOURCE.get()) out.add(metaLine("enchantoverhaul.tooltip.source", sourceName(id.getNamespace())));
            if (ClientConfig.SHOW_COMPATIBLE_TAGS.get()) appendTags(out, holder);
        }
    }

    private static List<EnchantmentInstance> getOfferEnchantments(EnchantmentMenu menu, int row, net.minecraft.core.RegistryAccess registries) {
        ItemStack stack = menu.getSlot(0).getItem();
        if (stack.isEmpty()) return List.of();
        var possible = registries.registryOrThrow(Registries.ENCHANTMENT).getTag(EnchantmentTags.IN_ENCHANTING_TABLE);
        if (possible.isEmpty()) return List.of();
        RandomSource random = RandomSource.create(menu.getEnchantmentSeed());
        List<EnchantmentInstance> candidates = List.of();
        // EnchantmentMenu reuses one RandomSource across all three offers: first it rolls the
        // three costs (the synchronized menu costs are already authoritative), then reseeds it
        // for each candidate list and consumes one random index to produce the clue seen in GUI.
        for (int current = 0; current < 3; current++) {
            random.setSeed((long)(menu.getEnchantmentSeed() + current));
            List<EnchantmentInstance> selected = EnchantmentHelper.selectEnchantment(random, stack, menu.costs[current], possible.get().stream());
            if (stack.is(Items.BOOK) && selected.size() > 1) selected.remove(random.nextInt(selected.size()));
            if (!selected.isEmpty()) random.nextInt(selected.size());
            if (current == row) candidates = selected;
        }
        return candidates;
    }

    private static ShelfData findNearbyShelfData(Minecraft mc) {
        if (mc.level == null || mc.player == null) return new ShelfData(0, 0.0F);
        long now = System.currentTimeMillis();
        if (cachedShelfWorld != mc.level || now - lastShelfScanMs >= SHELF_SCAN_INTERVAL_MS) {
            cachedShelfWorld = mc.level;
            lastShelfScanMs = now;
            Map<BlockPos, ShelfData> found = new HashMap<>();
            BlockPos player = mc.player.blockPosition();
            int radius = 8;
            BlockPos min = player.offset(-radius, -4, -radius);
            BlockPos max = player.offset(radius, 4, radius);
            for (BlockPos table : BlockPos.betweenClosed(min, max)) {
                if (!mc.level.hasChunkAt(table) || !mc.level.getBlockState(table).is(net.minecraft.world.level.block.Blocks.ENCHANTING_TABLE)) continue;
                int count = 0;
                float power = 0.0F;
                for (BlockPos offset : net.minecraft.world.level.block.EnchantingTableBlock.BOOKSHELF_OFFSETS) {
                    BlockPos shelf = table.offset(offset);
                    if (!mc.level.hasChunkAt(shelf) || !net.minecraft.world.level.block.EnchantingTableBlock.isValidBookShelf(mc.level, table, offset)) continue;
                    count++;
                    power += mc.level.getBlockState(shelf).getEnchantPowerBonus(mc.level, shelf);
                }
                found.put(table.immutable(), new ShelfData(count, power));
            }
            shelfDataByTable = Map.copyOf(found);
        }
        BlockPos nearest = null;
        double closest = Double.MAX_VALUE;
        for (BlockPos table : shelfDataByTable.keySet()) {
            double distance = table.distToCenterSqr(mc.player.position());
            if (distance < closest) { closest = distance; nearest = table; }
        }
        return nearest == null ? new ShelfData(0, 0.0F) : shelfDataByTable.getOrDefault(nearest, new ShelfData(0, 0.0F));
    }

    private static ChatFormatting nameColor(Holder<Enchantment> holder) {
        if (holder.is(net.minecraft.tags.EnchantmentTags.CURSE)) return ChatFormatting.RED;
        if (holder.is(net.minecraft.tags.EnchantmentTags.TREASURE)) return ChatFormatting.GOLD;
        return ChatFormatting.AQUA;
    }

    private static Optional<MutableComponent> findDescription(Holder<Enchantment> holder, int level) {
        ResourceLocation id = holder.unwrapKey().map(key -> key.location()).orElse(null);
        if (id != null) {
            String root = "enchantment." + id.getNamespace() + "." + id.getPath() + ".";
            for (String suffix : List.of("desc", "description", "info")) {
                String key = root + suffix + "." + level;
                if (net.minecraft.client.resources.language.I18n.exists(key)) return Optional.of(Component.translatable(key));
                key = root + suffix;
                if (net.minecraft.client.resources.language.I18n.exists(key)) return Optional.of(Component.translatable(key));
            }
        }
        if (holder.value().description().getContents() instanceof TranslatableContents t) {
            String key = t.getKey() + ".desc";
            if (net.minecraft.client.resources.language.I18n.exists(key)) return Optional.of(Component.translatable(key));
        }
        return Optional.empty();
    }

    private static void appendTags(List<Component> out, Holder<Enchantment> holder) {
        HolderSet<Item> items = holder.value().definition().supportedItems();
        if (items instanceof HolderSet.Named<Item> named) out.add(metaLine("enchantoverhaul.tooltip.items", named.unwrapKey().map(k -> "#" + k.location()).orElse("custom item set")));
    }

    private static Component metaLine(String key, String value) {
        return Component.literal("  ").append(Component.translatable(key).withStyle(ChatFormatting.DARK_GRAY)).append(Component.literal(value).withStyle(ChatFormatting.GRAY));
    }
    private static String sourceName(String namespace) {
        return net.minecraftforge.fml.ModList.get().getModContainerById(namespace).map(c -> c.getModInfo().getDisplayName()).orElse(namespace);
    }
    private static int hoveredRow(EnchantmentScreen screen, int x, int y) {
        int left = (screen.width - 176) / 2, top = (screen.height - 166) / 2;
        for (int row = 0; row < 3; row++) if (x - left >= 60 && x - left < 168 && y - top >= 14 + 19 * row && y - top < 31 + 19 * row) return row;
        return -1;
    }
}
