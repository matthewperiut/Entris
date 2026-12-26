package com.matthewperiut.entris;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** Rules shared by the client (what to offer) and the server (what to accept). */
public class Enchantments {
    public static List<Enchantment> available(ItemStack stack, String disabled) {
        List<Enchantment> result = new ArrayList<>();
        for (Enchantment enchantment : BuiltInRegistries.ENCHANTMENT) {
            if (enchantment.canEnchant(stack) && !isDisabled(id(enchantment), disabled))
                result.add(enchantment);
        }
        return result;
    }

    /** Full namespace:path, so modded enchantments survive the trip to the server. */
    public static String id(Enchantment enchantment) {
        return String.valueOf(BuiltInRegistries.ENCHANTMENT.getKey(enchantment));
    }

    public static boolean compatible(Enchantment wanted, Collection<Enchantment> chosen) {
        return chosen.stream().allMatch(other -> other == wanted || other.isCompatibleWith(wanted));
    }

    static boolean isDisabled(String id, String disabled) {
        String path = id.substring(id.indexOf(':') + 1);
        for (String entry : disabled.split(",")) {
            entry = entry.trim();
            if (!entry.isEmpty() && (entry.contains(":") ? id.equals(entry) : path.contains(entry)))
                return true;
        }
        return false;
    }
}
