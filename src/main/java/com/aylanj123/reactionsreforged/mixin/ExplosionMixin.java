package com.aylanj123.reactionsreforged.mixin;

import com.aylanj123.ragdollsreforged.MobBudget;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.leo.ragdollreactions.neoforge.RagdollReactionsNeoForge;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = RagdollReactionsNeoForge.class, remap = false)
public abstract class ExplosionMixin {
    @WrapMethod(method = "onExplosionDetonate")
    private static void countForOwner(ExplosionEvent.Detonate event, Operation<Void> original) {
        // The nearest observer can be somebody else standing in the pen.
        if (event.getExplosion().getIndirectSourceEntity() instanceof ServerPlayer player) {
            MobBudget.withSource(player, () -> original.call(event));
        } else {
            original.call(event);
        }
    }
}
