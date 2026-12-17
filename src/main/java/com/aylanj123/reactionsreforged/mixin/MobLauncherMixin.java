package com.aylanj123.reactionsreforged.mixin;

import dev.leo.ragdollreactions.physics.ReactionMobLauncher;
import dev.leo.sableplayerragdoll.mob.MobRagdollAssembly;
import dev.leo.sableplayerragdoll.mob.api.MobRagdollSession;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.UUID;

@Mixin(value = ReactionMobLauncher.class, remap = false)
public abstract class MobLauncherMixin {
    @Shadow @Final private static Map<UUID, Long> MOB_COOLDOWNS;
    @Unique private static long reforgedLastCleanup;

    // The first age check only decides whether to wait. Missing assemblies also return -1,
    // which used to skip removal forever when a client never sent the model.
    @Redirect(method = "onPostPhysicsTick", at = @At(value = "INVOKE", ordinal = 0,
            target = "Ldev/leo/sableplayerragdoll/mob/api/MobRagdollSession;elapsedTicks()J"))
    private static long waitForModel(MobRagdollSession session) {
        LivingEntity mob = session.entity();
        return !mob.isRemoved() && MobRagdollAssembly.hasPendingLaunch(mob.getUUID()) ? -1L : 0L;
    }

    @Inject(method = "canTarget", at = @At("HEAD"))
    private static void clearExpiredCooldowns(LivingEntity mob, long now, CallbackInfoReturnable<Boolean> callback) {
        if (now >= reforgedLastCleanup && now - reforgedLastCleanup < 1200) return;
        reforgedLastCleanup = now;
        MOB_COOLDOWNS.values().removeIf(until -> until <= now);
    }
}
