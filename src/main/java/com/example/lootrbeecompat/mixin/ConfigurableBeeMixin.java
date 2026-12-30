package com.example.lootrbeecompat.mixin;

import com.example.lootrbeecompat.CompatChecks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "cy.jdkdigital.productivebees.common.entity.bee.ConfigurableBee", remap = false)
public abstract class ConfigurableBeeMixin {
    @Inject(method = "isFlowerValid(Lnet/minecraft/core/BlockPos;)Z", at = @At("HEAD"), cancellable = true, require = 0)
    private void lootrbeecompat$acceptOpenedLootr(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        Object bee = this;
        Object levelObject = CompatChecks.invoke(bee, "level");
        if (CompatChecks.isSussyBee(bee) && levelObject instanceof Level level
                && CompatChecks.isOpenedLootrBrushable(level, pos)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "postPollinate()V",
            at = @At(value = "INVOKE", target = "Lcy/jdkdigital/productivebees/common/entity/bee/ProductiveBee;postPollinate()V", shift = At.Shift.AFTER),
            require = 0)
    private void lootrbeecompat$restoreVanillaBlockBeforeSusLootAssignment(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        if (CompatChecks.isSussyBee(this)) {
            // The original Productive Bees "sus" branch now sees a vanilla BrushableBlockEntity,
            // assigns its normal archaeology loot table/seed, and clears savedFlowerPos itself.
            CompatChecks.replaceOpenedLootrWithVanilla(this);
        }
    }
}
