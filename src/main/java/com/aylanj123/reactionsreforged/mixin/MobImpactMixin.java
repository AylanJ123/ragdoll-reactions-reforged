package com.aylanj123.reactionsreforged.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.leo.ragdollreactions.physics.MobImpactReactionHandler;
import dev.leo.sableplayerragdoll.mob.block.entity.MobRagdollPartBlockEntity;
import dev.ryanhcode.sable.sublevel.SubLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = MobImpactReactionHandler.class, remap = false)
public abstract class MobImpactMixin {
    // A tumbling mob shouldn't launch the rest of the herd as it rolls through it.
    @ModifyExpressionValue(method = "onMobTick", at = @At(value = "INVOKE",
            target = "Ldev/ryanhcode/sable/sublevel/entity_collision/SubLevelEntityCollision$FirstCollisionInfo;horizontal()Z"))
    private static boolean canLaunch(boolean horizontal, @Local SubLevel subLevel) {
        if (!horizontal || subLevel == null || subLevel.getPlot() == null) return horizontal;
        for (var actor : subLevel.getPlot().getBlockEntityActors()) {
            if (actor instanceof MobRagdollPartBlockEntity) return false;
        }
        return true;
    }
}
