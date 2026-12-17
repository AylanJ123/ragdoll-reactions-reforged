package com.aylanj123.reactionsreforged.mixin;

import com.aylanj123.ragdollsreforged.MobBudget;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.leo.ragdollreactions.physics.MobExplosionReactionHandler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Mixin(value = MobExplosionReactionHandler.class, remap = false)
public abstract class MobExplosionMixin {
    @WrapMethod(method = "onExplosion")
    private static void countMobs(ServerLevel level, Vec3 center, double power, Operation<Void> original) {
        MobBudget.inExplosion(() -> original.call(level, center, power));
    }

    @ModifyExpressionValue(method = "onExplosion", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"))
    private static List<Mob> closestFirst(List<Mob> mobs, ServerLevel level, Vec3 center, double power) {
        if (mobs.size() < 2) return mobs;
        List<Mob> sorted = new ArrayList<>(mobs);
        sorted.sort(Comparator.comparingDouble(mob -> center.distanceToSqr(mob.getX(),
                mob.getY() + mob.getBbHeight() * 0.5, mob.getZ())));
        return sorted;
    }

    // Stop the reaction loop before the rest of the herd generates launch events.
    @Inject(method = "onExplosion", cancellable = true, at = @At(value = "INVOKE",
            target = "Ldev/leo/ragdollreactions/physics/ReactionMobLauncher;canTarget(Lnet/minecraft/world/entity/LivingEntity;J)Z"))
    private static void stopWhenFull(ServerLevel level, Vec3 center, double power, CallbackInfo callback) {
        if (MobBudget.explosionFull()) callback.cancel();
    }
}
