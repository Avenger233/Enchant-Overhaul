package com.avenger233.enchantoverhaul.network;

import com.avenger233.enchantoverhaul.EnchantOverhaul;
import com.avenger233.enchantoverhaul.EnchantingOffers;
import com.avenger233.enchantoverhaul.RerollRules;
import com.avenger233.enchantoverhaul.config.ServerConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Server-authoritative reroll of the menu seed and clues; costs and the player's own seed stay untouched. */
@EventBusSubscriber(modid = EnchantOverhaul.MOD_ID)
public final class RerollEnchantingOffersHandler {
    private static final Map<UUID, Integer> LAST_REROLL_TICK = new HashMap<>();
    private static final RandomSource SEEDS = RandomSource.create();

    private RerollEnchantingOffersHandler() {}

    public static void handle(ServerPlayer player) {
        RerollRules rules = ServerConfig.rules();
        if (!rules.enabled()) return;
        if (!(player.containerMenu instanceof EnchantmentMenu menu)) return;
        // stillValid checks the server's actual table position and vanilla interaction radius.
        if (!player.isAlive() || player.isRemoved() || !menu.stillValid(player)) return;

        ItemStack input = menu.getSlot(0).getItem();
        if (input.isEmpty() || !input.isEnchantable()) return;
        if (menu.costs[0] <= 0 && menu.costs[1] <= 0 && menu.costs[2] <= 0) return;

        int now = player.server.getTickCount();
        Integer last = LAST_REROLL_TICK.get(player.getUUID());
        if (last != null && now >= last && now - last < rules.cooldownTicks()) return;

        boolean charge = rules.levelCost() > 0 && !player.hasInfiniteMaterials();
        if (charge && player.experienceLevel < rules.levelCost()) return;

        var registries = player.registryAccess();
        IdMap<Holder<Enchantment>> ids = registries.registryOrThrow(Registries.ENCHANTMENT).asHolderIdMap();
        int seed = SEEDS.nextInt();
        for (int option = 0; option < 3; option++) {
            menu.enchantClue[option] = -1;
            menu.levelClue[option] = -1;
            EnchantingOffers.Offer offer = EnchantingOffers.roll(registries, input, seed, option, menu.costs[option]);
            if (offer.clue() != null) {
                menu.enchantClue[option] = ids.getId(offer.clue().enchantment);
                menu.levelClue[option] = offer.clue().level;
            }
        }
        menu.setData(3, seed); // menu-only seed; Player.getEnchantmentSeed() is not changed.
        LAST_REROLL_TICK.put(player.getUUID(), now);
        if (charge) player.giveExperienceLevels(-rules.levelCost());
        menu.broadcastChanges();
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        LAST_REROLL_TICK.remove(event.getEntity().getUUID());
    }
}
