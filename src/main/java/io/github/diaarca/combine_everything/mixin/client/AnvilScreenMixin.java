package io.github.diaarca.combine_everything.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AnvilScreen.class)
abstract class AnvilScreenMixin {
    // Let the existing label and affordability color use the actual level cost.
    @ModifyExpressionValue(
        method = "extractLabels",
        at = @At(value = "INVOKE",
                 target = "Lnet/minecraft/client/player/" +
                          "LocalPlayer;hasInfiniteMaterials()Z"))
    private boolean
    combineEverything$showFullCost(boolean creative) {
        return true;
    }
}
