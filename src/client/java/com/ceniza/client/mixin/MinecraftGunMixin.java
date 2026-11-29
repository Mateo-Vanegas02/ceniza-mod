package com.ceniza.client.mixin;

import com.ceniza.client.gun.ClientGunHandler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Con un arma en la mano, el clic izquierdo dispara en lugar de golpear o picar. */
@Mixin(Minecraft.class)
public abstract class MinecraftGunMixin {
	@Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
	private void ceniza$cancelAttack(CallbackInfoReturnable<Boolean> cir) {
		if (ClientGunHandler.isHoldingGun(((Minecraft) (Object) this).player)) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
	private void ceniza$cancelMining(boolean leftClick, CallbackInfo ci) {
		if (ClientGunHandler.isHoldingGun(((Minecraft) (Object) this).player)) {
			ci.cancel();
		}
	}
}
