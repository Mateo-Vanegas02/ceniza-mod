package com.ceniza.client.mixin;

import com.ceniza.client.gun.OpticState;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Mirando por la mira nocturna, la iluminación se calcula como con el efecto de visión nocturna. */
@Mixin(LightTexture.class)
public abstract class LightTextureOpticMixin {
	@Redirect(method = "updateLightTexture", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/client/player/LocalPlayer;hasEffect(Lnet/minecraft/core/Holder;)Z", ordinal = 0))
	private boolean ceniza$nvHasEffect(LocalPlayer player, Holder<MobEffect> effect) {
		return OpticState.nightVision() || player.hasEffect(effect);
	}

	@Redirect(method = "updateLightTexture", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/client/renderer/GameRenderer;getNightVisionScale(Lnet/minecraft/world/entity/LivingEntity;F)F"))
	private float ceniza$nvScale(LivingEntity entity, float partial) {
		return OpticState.nightVision() ? 1.0F : GameRenderer.getNightVisionScale(entity, partial);
	}
}
