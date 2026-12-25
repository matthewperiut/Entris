package com.matthewperiut.entris;

import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** Rules shared by the client (what to offer) and the server (what to accept). */
public class Enchantments {
    public static List<Holder<Enchantment>> available(RegistryAccess registries, ItemStack stack, String disabled) {
        List<Holder<Enchantment>> result = new ArrayList<>();
        registries.lookupOrThrow(Registries.ENCHANTMENT).listElements().forEach(holder -> {
            if (holder.value().canEnchant(stack) && !isDisabled(holder.getRegisteredName(), disabled))
                result.add(holder);
        });
        return result;
    }

    public static boolean compatible(Holder<Enchantment> wanted, Collection<Holder<Enchantment>> chosen) {
        return chosen.stream().allMatch(other -> other.equals(wanted) || Enchantment.areCompatible(other, wanted));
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
