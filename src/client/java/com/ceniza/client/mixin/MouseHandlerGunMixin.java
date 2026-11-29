package com.ceniza.client.mixin;

import com.ceniza.client.gun.GunAnimations;
import com.ceniza.gun.GunItem;
import com.ceniza.gun.GunStats;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Con zoom, el ratón se mueve en proporción al aumento: con una 8x no salta la mira de un lado a otro. */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerGunMixin {
	@Redirect(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
	private void ceniza$aimSensitivity(LocalPlayer player, double yaw, double pitch) {
		double k = 1.0;
		if (player.getMainHandItem().getItem() instanceof GunItem) {
			float ease = GunAnimations.aimEase(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true));
			if (ease > 0.0F) {
				float zoom = GunStats.of(player.getMainHandItem()).zoom;
				k = Mth.lerp(ease, 1.0F, Math.min(1.0F, zoom * 1.25F));
			}
		}
		player.turn(yaw * k, pitch * k);
	}
}
