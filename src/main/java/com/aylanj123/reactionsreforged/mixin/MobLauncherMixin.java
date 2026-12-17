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

    // Both age checks used to rebuild the list of loaded bodies for every physics step.
    // Only an outstanding model request should skip the native cleanup check.
    @Redirect(method = "onPostPhysicsTick", at = @At(value = "INVOKE",
            target = "Ldev/leo/sableplayerragdoll/mob/api/MobRagdollSession;elapsedTicks()J"))
    private static long reactionAge(MobRagdollSession session) {
        LivingEntity mob = session.entity();
        if (mob.isRemoved()) return 0;
        if (MobRagdollAssembly.hasPendingLaunch(mob.getUUID())) return -1;
        var saved = mob.getPersistentData().getCompound("sable_player_ragdoll_mob_recovery");
        return Math.max(0, mob.level().getGameTime() - saved.getLong("CreatedAt"));
    }

    @Inject(method = "canTarget", at = @At("HEAD"))
    private static void clearExpiredCooldowns(LivingEntity mob, long now, CallbackInfoReturnable<Boolean> callback) {
        if (now >= reforgedLastCleanup && now - reforgedLastCleanup < 1200) return;
        reforgedLastCleanup = now;
        MOB_COOLDOWNS.values().removeIf(until -> until <= now);
    }
}
