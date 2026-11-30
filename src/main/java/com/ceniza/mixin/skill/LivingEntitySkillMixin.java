package com.ceniza.mixin.skill;

import com.ceniza.skill.SkillCombat;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Aplica al daño los nodos del árbol de especialidades (más daño, menos daño, inmunidades). */
@Mixin(LivingEntity.class)
abstract class LivingEntitySkillMixin {
	@Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
	private void ceniza$skillDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir,
			@Local(argsOnly = true) LocalFloatRef amountRef) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (self.level().isClientSide()) {
			return;
		}
		float out = SkillCombat.modifyDamage(self, source, amountRef.get());
		if (out < 0.0F) {
			cir.setReturnValue(false);
		} else {
			amountRef.set(out);
		}
	}
}
