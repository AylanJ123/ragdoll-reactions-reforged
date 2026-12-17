package com.aylanj123.reactionsreforged.mixin;

import com.aylanj123.ragdollsreforged.Limits;
import dev.leo.ragdollreactions.physics.MobDamageReactionHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = MobDamageReactionHandler.class, remap = false)
public abstract class MobDamageMixin {
    @ModifyConstant(method = "onMobDamaged", constant = @Constant(doubleValue = 0.3))
    private static double damageChance(double original) {
        return Limits.damageChance.get();
    }
}
