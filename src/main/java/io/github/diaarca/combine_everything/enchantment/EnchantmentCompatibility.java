package io.github.diaarca.combine_everything.enchantment;

import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

public final class EnchantmentCompatibility {
    private static final Set<Set<ResourceKey<Enchantment>>> ALLOWED_PAIRS =
        Set.of(Set.of(Enchantments.INFINITY, Enchantments.MENDING),
               Set.of(Enchantments.MULTISHOT, Enchantments.PIERCING));

    private EnchantmentCompatibility() {}

    public static boolean allowsException(Holder<Enchantment> first,
                                          Holder<Enchantment> second) {
        var firstKey = first.keyOrNull();
        var secondKey = second.keyOrNull();
        if (firstKey == null || secondKey == null ||
            firstKey.equals(secondKey)) {
            return false;
        }
        return ALLOWED_PAIRS.contains(Set.of(firstKey, secondKey));
    }
}
