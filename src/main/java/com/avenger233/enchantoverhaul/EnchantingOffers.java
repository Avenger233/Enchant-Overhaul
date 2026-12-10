package com.avenger233.enchantoverhaul;

import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Mirrors EnchantmentMenu#getEnchantmentList plus its clue roll, shared by client preview and server reroll. */
public final class EnchantingOffers {
    private EnchantingOffers() {}

    public record Offer(List<EnchantmentInstance> candidates, @Nullable EnchantmentInstance clue) {
        public static final Offer EMPTY = new Offer(List.of(), null);
    }

    public static Offer roll(RegistryAccess registries, ItemStack stack, int seed, int option, int cost) {
        if (stack.isEmpty() || cost <= 0) return Offer.EMPTY;
        var possible = registries.registryOrThrow(Registries.ENCHANTMENT).getTag(EnchantmentTags.IN_ENCHANTING_TABLE);
        if (possible.isEmpty()) return Offer.EMPTY;
        // Vanilla reseeds one LegacyRandomSource with (seed + option) for every option.
        RandomSource random = RandomSource.create((long)(seed + option));
        List<EnchantmentInstance> candidates = new ArrayList<>(
                EnchantmentHelper.selectEnchantment(random, stack, cost, possible.get().stream()));
        if (stack.is(Items.BOOK) && candidates.size() > 1) candidates.remove(random.nextInt(candidates.size()));
        if (candidates.isEmpty()) return Offer.EMPTY;
        EnchantmentInstance clue = candidates.get(random.nextInt(candidates.size()));
        return new Offer(List.copyOf(candidates), clue);
    }
}
