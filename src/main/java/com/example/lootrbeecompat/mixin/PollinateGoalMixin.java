package com.example.lootrbeecompat.mixin;

import com.example.lootrbeecompat.CompatChecks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Pseudo
@Mixin(targets = "cy.jdkdigital.productivebees.common.entity.bee.ProductiveBee$PollinateGoal", remap = false)
public abstract class PollinateGoalMixin {
    @Inject(method = "findNearbyFlower()Ljava/util/Optional;", at = @At("RETURN"), cancellable = true, require = 0)
    private void lootrbeecompat$findOpenedLootrTarget(CallbackInfoReturnable<Optional<BlockPos>> cir) {
        Optional<BlockPos> current = cir.getReturnValue();
        if (current != null && current.isPresent()) return;

        Object bee = CompatChecks.outerBee(this);
        if (bee == null || !CompatChecks.isSussyBee(bee)) return;
        Object levelObject = CompatChecks.invoke(bee, "level");
        Object originObject = CompatChecks.invoke(bee, "blockPosition");
        if (!(levelObject instanceof Level level) || !(originObject instanceof BlockPos origin)) return;

        BlockPos.betweenClosedStream(origin.offset(-5, -5, -5), origin.offset(5, 5, 5))
                .filter(pos -> origin.distSqr(pos) <= 25)
                .filter(pos -> CompatChecks.isOpenedLootrBrushable(level, pos))
                .findFirst()
                .ifPresent(pos -> cir.setReturnValue(Optional.of(pos.immutable())));
    }
}
