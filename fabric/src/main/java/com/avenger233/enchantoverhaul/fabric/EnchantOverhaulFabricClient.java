package com.avenger233.enchantoverhaul.fabric;
import com.avenger233.enchantoverhaul.client.ClientServerRules;
import com.avenger233.enchantoverhaul.network.ServerRerollRulesPayload;

import com.avenger233.enchantoverhaul.config.ClientConfig;
import com.avenger233.enchantoverhaul.network.RerollEnchantingOffersPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.EnchantmentMenu;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EnchantingTableBlock;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;

public final class EnchantOverhaulFabricClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        ClientConfig.load();
        ClientPlayNetworking.registerGlobalReceiver(ServerRerollRulesPayload.TYPE,
                (payload, context) -> context.client().execute(() -> ClientServerRules.update(payload.enabled(), payload.cooldownTicks(), payload.levelCost(), payload.accepted())));
        ItemTooltipCallback.EVENT.register(EnchantOverhaulFabricClient::appendEnchantmentDetails);
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof EnchantmentScreen enchantmentScreen) {
                ScreenEvents.afterRender(screen).register((rendered, graphics, mouseX, mouseY, tickDelta) -> { renderBookshelfPower(rendered, graphics); renderCandidates(rendered, graphics, mouseX, mouseY); });
            }
            if (screen instanceof EnchantmentScreen enchantmentScreen && ClientConfig.ENCHANTING_TABLE_ENABLE_REROLL) {
                int x = (screen.width - 176) / 2 + 60;
                int y = (screen.height - 166) / 2 + 72;
                Screens.getButtons(screen).add(Button.builder(Component.translatable("enchantoverhaul.button.reroll"),
                        button -> ClientPlayNetworking.send(new RerollEnchantingOffersPayload()))
                        .bounds(x, y, 108, 12)
                        .tooltip(Tooltip.create(Component.translatable("enchantoverhaul.button.reroll.tooltip")))
                        .build());
            }
        });
    }

    private static void renderCandidates(net.minecraft.client.gui.screens.Screen raw, GuiGraphics graphics, int mouseX, int mouseY) {
        if (!(raw instanceof EnchantmentScreen screen) || !ClientConfig.ENABLE_ENCHANTING_TABLE_DETAILS || !ClientConfig.ENCHANTING_TABLE_SHOW_CANDIDATES) return;
        Minecraft mc=Minecraft.getInstance(); if(mc.level==null) return;
        int left=(screen.width-176)/2, top=(screen.height-166)/2, row=-1;
        for(int i=0;i<3;i++) if(mouseX-left>=60 && mouseX-left<168 && mouseY-top>=14+19*i && mouseY-top<31+19*i) { row=i; break; }
        if(row<0) return;
        EnchantmentMenu menu=screen.getMenu(); ItemStack input=menu.getSlot(0).getItem(); if(input.isEmpty()) return;
        var possible=mc.level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getTag(EnchantmentTags.IN_ENCHANTING_TABLE);
        if(possible.isEmpty()) return;
        RandomSource random=RandomSource.create(menu.getEnchantmentSeed()); List<EnchantmentInstance> found=List.of();
        for(int i=0;i<3;i++) { random.setSeed((long)(menu.getEnchantmentSeed()+i)); List<EnchantmentInstance> selected=EnchantmentHelper.selectEnchantment(random,input,menu.costs[i],possible.get().stream());
            if(input.is(Items.BOOK)&&selected.size()>1) selected.remove(random.nextInt(selected.size())); if(!selected.isEmpty()) random.nextInt(selected.size()); if(i==row) found=selected; }
        if(found.isEmpty()) return;
        List<Component> lines=new ArrayList<>(); lines.add(Component.translatable("enchantoverhaul.tooltip.offer.candidates",found.size()).withStyle(ChatFormatting.GRAY));
        for(EnchantmentInstance entry:found) { lines.add(Enchantment.getFullname(entry.enchantment,entry.level).copy().withStyle(ChatFormatting.AQUA)); if(ClientConfig.ENCHANTING_TABLE_DESCRIPTIONS) findDescription(entry.enchantment,entry.level).ifPresent(d->lines.add(Component.literal("  ").append(d.withStyle(ChatFormatting.GRAY)))); }
        graphics.renderTooltip(mc.font,lines,Optional.empty(),mouseX+12,mouseY+8);
    }

    private record ShelfData(int count, float power) {}
    private static long lastShelfScan;
    private static net.minecraft.world.level.Level shelfWorld;
    private static Map<BlockPos, ShelfData> shelves = Map.of();

    private static void renderBookshelfPower(net.minecraft.client.gui.screens.Screen screen, GuiGraphics graphics) {
        if (!(screen instanceof EnchantmentScreen) || !ClientConfig.ENABLE_ENCHANTING_TABLE_DETAILS || !ClientConfig.ENCHANTING_TABLE_SHOW_BOOKSHELF_POWER) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        long now = System.currentTimeMillis();
        if (shelfWorld != mc.level || now - lastShelfScan > 1000L) {
            shelfWorld = mc.level; lastShelfScan = now;
            Map<BlockPos, ShelfData> found = new HashMap<>();
            BlockPos player = mc.player.blockPosition();
            for (BlockPos table : BlockPos.betweenClosed(player.offset(-8,-4,-8), player.offset(8,4,8))) {
                if (!mc.level.hasChunkAt(table) || !mc.level.getBlockState(table).is(Blocks.ENCHANTING_TABLE)) continue;
                int count=0; float power=0;
                for (BlockPos offset : EnchantingTableBlock.BOOKSHELF_OFFSETS) {
                    BlockPos shelf=table.offset(offset);
                    if (!mc.level.hasChunkAt(shelf) || !EnchantingTableBlock.isValidBookShelf(mc.level, table, offset)) continue;
                    count++; if (mc.level.getBlockState(shelf).is(Blocks.BOOKSHELF) || mc.level.getBlockState(shelf).is(Blocks.CHISELED_BOOKSHELF)) power += 1.0F;
                }
                found.put(table.immutable(), new ShelfData(count,power));
            }
            shelves=Map.copyOf(found);
        }
        ShelfData nearest=new ShelfData(0,0); double best=Double.MAX_VALUE;
        for (var e:shelves.entrySet()) { double d=e.getKey().distToCenterSqr(mc.player.position()); if(d<best){best=d;nearest=e.getValue();} }
        int power=Math.max(0,Math.min(15,(int)nearest.power()));
        Component label=Component.translatable("enchantoverhaul.enchanting.power_short",power);
        float scale=(float)Math.max(.1,Math.min(ClientConfig.ENCHANTING_TABLE_POWER_FONT_SIZE,164.0/Math.max(1,mc.font.width(label))));
        int center=Math.max(6,Math.min(170,ClientConfig.ENCHANTING_TABLE_POWER_X));
        int y=Math.max(0,Math.min(14-mc.font.lineHeight,ClientConfig.ENCHANTING_TABLE_POWER_Y));
        graphics.pose().pushPose(); graphics.pose().translate((screen.width-176)/2+center,(screen.height-166)/2+y,0); graphics.pose().scale(scale,scale,1);
        graphics.drawCenteredString(mc.font,label,0,0,parseColor(ClientConfig.ENCHANTING_TABLE_POWER_COLOR)); graphics.pose().popPose();
    }
    private static int parseColor(String color) { try { return 0xFF000000 | Integer.parseInt(color.substring(1),16); } catch (RuntimeException e) { return 0xFFFFFFFF; } }

    private static void appendEnchantmentDetails(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context,
                                                  net.minecraft.world.item.TooltipFlag type, List<Component> lines) {
        if (!ClientConfig.ENABLE_ENCHANTED_ITEM_DETAILS || stack.isEmpty()) return;
        if (ClientConfig.SHIFT_ONLY && !Screen.hasShiftDown()) return;
        ItemEnchantments active = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        ItemEnchantments stored = stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
        if (active.isEmpty() && stored.isEmpty()) return;
        if (ClientConfig.REPLACE_VANILLA_LINES) {
            List<String> names = new ArrayList<>();
            for (var entry : active.entrySet()) names.add(Enchantment.getFullname(entry.getKey(), entry.getIntValue()).getString());
            for (var entry : stored.entrySet()) names.add(Enchantment.getFullname(entry.getKey(), entry.getIntValue()).getString());
            lines.removeIf(line -> names.contains(line.getString()));
        }
        lines.add(Component.empty());
        lines.add(Component.translatable("enchantoverhaul.tooltip.header").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        appendEntries(lines, active);
        appendEntries(lines, stored);
    }

    private static void appendEntries(List<Component> lines, ItemEnchantments entries) {
        for (var entry : entries.entrySet()) {
            Holder<Enchantment> holder = entry.getKey();
            int level = entry.getIntValue();
            lines.add(Enchantment.getFullname(holder, level).copy().withStyle(holder.is(net.minecraft.tags.EnchantmentTags.CURSE)
                    ? ChatFormatting.RED : holder.is(net.minecraft.tags.EnchantmentTags.TREASURE) ? ChatFormatting.GOLD : ChatFormatting.AQUA));
            if (ClientConfig.SHOW_DESCRIPTION) findDescription(holder, level).ifPresent(desc -> lines.add(
                    Component.literal("  ❖ ").withStyle(ChatFormatting.DARK_GRAY).append(desc.withStyle(ChatFormatting.GRAY))));
            if (ClientConfig.SHOW_CURRENT_LEVEL || ClientConfig.SHOW_MAX_LEVEL) {
                MutableComponent line = Component.literal("  ").append(Component.translatable("enchantoverhaul.tooltip.level").withStyle(ChatFormatting.DARK_GRAY));
                if (ClientConfig.SHOW_CURRENT_LEVEL) line.append(Component.literal(Integer.toString(level)).withStyle(ChatFormatting.GRAY));
                if (ClientConfig.SHOW_CURRENT_LEVEL && ClientConfig.SHOW_MAX_LEVEL) line.append(Component.literal(" / ").withStyle(ChatFormatting.DARK_GRAY));
                if (ClientConfig.SHOW_MAX_LEVEL) line.append(Component.literal(Integer.toString(holder.value().getMaxLevel())).withStyle(ChatFormatting.GRAY));
                lines.add(line);
            }
            ResourceLocation id = holder.unwrapKey().map(k -> k.location()).orElse(null);
            if (id != null && ClientConfig.SHOW_ID) lines.add(metaLine("enchantoverhaul.tooltip.id", id.toString()));
        }
    }

    private static java.util.Optional<MutableComponent> findDescription(Holder<Enchantment> holder, int level) {
        ResourceLocation id = holder.unwrapKey().map(k -> k.location()).orElse(null);
        if (id == null) return java.util.Optional.empty();
        String root = "enchantment." + id.getNamespace() + "." + id.getPath() + ".";
        for (String suffix : List.of("desc", "description", "info")) {
            String key = root + suffix + "." + level;
            if (net.minecraft.client.resources.language.I18n.exists(key)) return java.util.Optional.of(Component.translatable(key));
            key = root + suffix;
            if (net.minecraft.client.resources.language.I18n.exists(key)) return java.util.Optional.of(Component.translatable(key));
        }
        return java.util.Optional.empty();
    }

    private static Component metaLine(String key, String value) {
        return Component.literal("  ").append(Component.translatable(key).withStyle(ChatFormatting.DARK_GRAY))
                .append(Component.literal(value).withStyle(ChatFormatting.GRAY));
    }

}
