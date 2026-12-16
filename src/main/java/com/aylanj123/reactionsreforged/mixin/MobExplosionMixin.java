package com.aylanj123.reactionsreforged.mixin;

import com.aylanj123.ragdollsreforged.MobBudget;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.leo.ragdollreactions.physics.MobExplosionReactionHandler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = MobExplosionReactionHandler.class, remap = false)
public abstract class MobExplosionMixin {
    @WrapMethod(method = "onExplosion")
    private static void countMobs(ServerLevel level, Vec3 center, double power, Operation<Void> original) {
        MobBudget.inExplosion(() -> original.call(level, center, power));
    }
}
