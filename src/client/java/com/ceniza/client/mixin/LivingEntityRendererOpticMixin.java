package com.ceniza.client.mixin;

import com.ceniza.client.gun.OpticState;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Con la térmica, los cuerpos vivos se tiñen casi de blanco (el filtro los convierte en firma de calor). */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererOpticMixin {
	@Inject(method = "getOverlayCoords", at = @At("HEAD"), cancellable = true)
	private static void ceniza$thermalOverlay(LivingEntity entity, float whiteOverlay, CallbackInfoReturnable<Integer> cir) {
		if (OpticState.thermal()) {
			cir.setReturnValue(OverlayTexture.pack(OverlayTexture.u(1.0F), OverlayTexture.v(false)));
		}
	}
}
