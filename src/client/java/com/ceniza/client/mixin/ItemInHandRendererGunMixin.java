package com.ceniza.client.mixin;

import com.ceniza.client.gun.GunAnimations;
import com.ceniza.gun.GunItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Aplica las animaciones del arma en primera persona. */
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererGunMixin {
	@Unique
	private boolean ceniza$pushed;

	@Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
	private void ceniza$animate(AbstractClientPlayer player, float partialTicks, float pitch, InteractionHand hand,
		float swingProgress, ItemStack stack, float equippedProgress, PoseStack poseStack, MultiBufferSource buffer,
		int light, CallbackInfo ci) {
		ceniza$pushed = false;
		if (hand == InteractionHand.MAIN_HAND && player instanceof LocalPlayer l && GunAnimations.scoped(l, partialTicks)) {
			ci.cancel();
			return;
		}
		if (hand == InteractionHand.MAIN_HAND && stack.getItem() instanceof GunItem && player instanceof LocalPlayer local) {
			poseStack.pushPose();
			ceniza$pushed = true;
			GunAnimations.apply(poseStack, local, stack, partialTicks);
		}
	}

	@Inject(method = "renderArmWithItem", at = @At("RETURN"))
	private void ceniza$restore(AbstractClientPlayer player, float partialTicks, float pitch, InteractionHand hand,
		float swingProgress, ItemStack stack, float equippedProgress, PoseStack poseStack, MultiBufferSource buffer,
		int light, CallbackInfo ci) {
		if (ceniza$pushed) {
			poseStack.popPose();
			ceniza$pushed = false;
		}
	}
}
