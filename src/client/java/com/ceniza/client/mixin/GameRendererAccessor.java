package com.ceniza.client.mixin;

import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Acceso al cargador de filtros de pantalla (privado en vanilla) para la mira nocturna y la térmica. */
@Mixin(GameRenderer.class)
public interface GameRendererAccessor {
	@Invoker("loadEffect")
	void ceniza$loadEffect(ResourceLocation id);
}
