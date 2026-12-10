package com.avenger233.enchantoverhaul.network;

import com.avenger233.enchantoverhaul.EnchantOverhaul;
import com.avenger233.enchantoverhaul.config.ServerConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Server-authoritative, configurable reroll of offers without changing their costs or player seed. */
@Mod.EventBusSubscriber(modid = EnchantOverhaul.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RerollEnchantingOffersHandler {
    private static final Map<UUID, Integer> LAST_REROLL_TICK = new HashMap<>();

    private RerollEnchantingOffersHandler() {}

    public static void handle(ServerPlayer player) {
        if (!ServerConfig.ALLOW_REROLL.get()) return;
        if (!(player.containerMenu instanceof EnchantmentMenu menu)) return;
        if (!player.isAlive() || player.isRemoved() || !menu.stillValid(player)) return;

        ItemStack input = menu.getSlot(0).getItem();
        if (input.isEmpty() || !input.isEnchantable()) return;
        if (menu.costs[0] <= 0 && menu.costs[1] <= 0 && menu.costs[2] <= 0) return;

        int now = player.server.getTickCount();
        int cooldown = ServerConfig.REROLL_COOLDOWN_TICKS.get();
        Integer last = LAST_REROLL_TICK.get(player.getUUID());
        if (last != null && now >= last && now - last < cooldown) return;

        int levelCost = ServerConfig.REROLL_LEVEL_COST.get();
        boolean charge = levelCost > 0 && !player.hasInfiniteMaterials();
        if (charge && player.experienceLevel < levelCost) return;

        var registry = player.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        var possible = registry.getTag(EnchantmentTags.IN_ENCHANTING_TABLE);
        if (possible.isEmpty()) return;

        int seed = RandomSource.create().nextInt();
        IdMap<Holder<Enchantment>> ids = registry.asHolderIdMap();
        for (int option = 0; option < 3; option++) {
            menu.enchantClue[option] = -1;
            menu.levelClue[option] = -1;
            int cost = menu.costs[option];
            if (cost <= 0) continue;

            RandomSource random = RandomSource.create((long)(seed + option));
            List<EnchantmentInstance> candidates = EnchantmentHelper.selectEnchantment(
                    random, input, cost, possible.get().stream());
            if (input.is(Items.BOOK) && candidates.size() > 1) {
                candidates.remove(random.nextInt(candidates.size()));
            }
            if (!candidates.isEmpty()) {
                EnchantmentInstance clue = candidates.get(random.nextInt(candidates.size()));
                menu.enchantClue[option] = ids.getId(clue.enchantment);
                menu.levelClue[option] = clue.level;
            }
        }

        menu.setData(3, seed);
        menu.broadcastChanges();
        LAST_REROLL_TICK.put(player.getUUID(), now);
        if (charge) player.giveExperienceLevels(-levelCost);
        if (LAST_REROLL_TICK.size() > 2048) {
            LAST_REROLL_TICK.entrySet().removeIf(entry -> now >= entry.getValue() && now - entry.getValue() > 1200);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        LAST_REROLL_TICK.remove(event.getEntity().getUUID());
    }
}
