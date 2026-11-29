package com.ceniza.client.mixin;

import com.ceniza.client.gun.GunAnimations;
import com.ceniza.gun.GunItem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Al apuntar con un arma no se dibuja la cruz de Minecraft: mandan las miras. */
@Mixin(Gui.class)
public abstract class GuiGunMixin {
	@Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
	private void ceniza$hideCrosshair(GuiGraphics g, DeltaTracker delta, CallbackInfo ci) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player != null && mc.player.getMainHandItem().getItem() instanceof GunItem
			&& GunAnimations.aimEase(delta.getGameTimeDeltaPartialTick(true)) > 0.6F) {
			ci.cancel();
		}
	}
}
