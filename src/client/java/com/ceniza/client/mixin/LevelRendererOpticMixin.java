package com.ceniza.client.mixin;

import com.ceniza.client.gun.OpticState;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Con la térmica, los seres se dibujan a plena luz: su calor se ve aunque estén a oscuras. */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererOpticMixin {
	@ModifyArg(method = "renderEntity", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;render(Lnet/minecraft/world/entity/Entity;DDDFFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"),
		index = 8)
	private int ceniza$thermalLight(int light) {
		return OpticState.thermal() ? 0xF000F0 : light;
	}
}
