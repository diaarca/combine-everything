package io.github.diaarca.combine_everything.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.diaarca.combine_everything.enchantment.EnchantmentCompatibility;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AnvilMenu.class)
abstract class AnvilMenuMixin {
    @Unique
    private static boolean combineEverything$isBook(ItemStack stack) {
        return stack.is(Items.ENCHANTED_BOOK) &&
            stack.has(DataComponents.STORED_ENCHANTMENTS);
    }

    @Unique
    private boolean combineEverything$usingBook() {
        return combineEverything$isBook(
            ((AnvilMenu)(Object)this).getSlot(1).getItem());
    }

    // Calculate the preview and price for one item without mutating the real
    // input.
    @ModifyExpressionValue(
        method = "createResultInternal",
        at = @At(value = "INVOKE",
                 target = "Lnet/minecraft/world/Container;getItem(I)Lnet/" +
                          "minecraft/world/item/ItemStack;",
                 ordinal = 0))
    private ItemStack
    combineEverything$previewOne(ItemStack input) {
        return input.getCount() > 1 && combineEverything$usingBook()
            ? input.copyWithCount(1)
            : input;
    }

    @ModifyExpressionValue(
        method = "createResultInternal",
        at = @At(value = "INVOKE",
                 target = "Lnet/minecraft/world/item/enchantment/" +
                          "EnchantmentHelper;canStoreEnchantments(Lnet/" +
                          "minecraft/world/item/ItemStack;)Z"))
    private boolean
    combineEverything$allowMissingComponent(boolean canStore) {
        return canStore || combineEverything$usingBook();
    }

    @ModifyExpressionValue(
        method = "createResultInternal",
        at = @At(
            value = "INVOKE",
            target =
                "Lnet/minecraft/world/item/" +
                "ItemStack;supportsEnchantment(Lnet/minecraft/core/Holder;)Z"))
    private boolean
    combineEverything$allowBook(boolean supported) {
        return supported || combineEverything$usingBook();
    }

    @WrapOperation(
        method = "createResultInternal",
        at = @At(value = "INVOKE",
                 target = "Lnet/minecraft/world/item/enchantment/" +
                          "Enchantment;areCompatible(Lnet/minecraft/core/" +
                          "Holder;Lnet/minecraft/core/Holder;)Z"))
    private boolean
    combineEverything$allowPair(Holder<Enchantment> first,
                                Holder<Enchantment> second,
                                Operation<Boolean> original) {
        return original.call(first, second) ||
            EnchantmentCompatibility.allowsException(first, second);
    }

    // Only the second creative-mode check discards results costing 40 levels or
    // more.
    @ModifyExpressionValue(
        method = "createResultInternal",
        at = @At(value = "INVOKE",
                 target = "Lnet/minecraft/world/entity/player/" +
                          "Player;hasInfiniteMaterials()Z",
                 ordinal = 1))
    private boolean
    combineEverything$bypassCostLimit(boolean creative) {
        return true;
    }

    // NeoForge snapshots the right input before the book is consumed.
    // Shift-click can empty the carried stack, so use that snapshot to identify
    // the operation.
    @WrapOperation(
        method = "onTake",
        at = @At(value = "INVOKE",
                 target = "Lnet/minecraft/world/Container;setItem(ILnet/" +
                          "minecraft/world/item/ItemStack;)V",
                 ordinal = 3))
    private void
    combineEverything$keepRemainder(Container inputs,
                                    int slot,
                                    ItemStack replacement,
                                    Operation<Void> original,
                                    @Local(ordinal = 2) ItemStack rightInput) {
        ItemStack left = inputs.getItem(slot);
        if (slot == 0 && left.getCount() > 1 &&
            combineEverything$isBook(rightInput)) {
            replacement = left.copyWithCount(left.getCount() - 1);
        }
        original.call(inputs, slot, replacement);
    }
}
