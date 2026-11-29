package com.ceniza.client.mixin;

import com.ceniza.client.gun.GunAnimations;
import com.ceniza.gun.GunItem;
import com.ceniza.gun.GunStats;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Zoom al apuntar con clic derecho. */
@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerGunMixin {
	@Inject(method = "getFieldOfViewModifier", at = @At("RETURN"), cancellable = true)
	private void ceniza$aimZoom(CallbackInfoReturnable<Float> cir) {
		AbstractClientPlayer self = (AbstractClientPlayer) (Object) this;
		if (self instanceof LocalPlayer && self.getMainHandItem().getItem() instanceof GunItem) {
			float ease = GunAnimations.aimEase(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true));
			if (ease > 0.0F) {
				float zoom = GunStats.of(self.getMainHandItem()).zoom;
				cir.setReturnValue(cir.getReturnValueF() * Mth.lerp(ease, 1.0F, zoom));
			}
		}
	}
}
