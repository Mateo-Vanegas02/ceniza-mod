package com.ceniza.client.render;

import com.ceniza.Ceniza;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** Renderer para divisiones con modelo no humanoide (reptante, alado, acechador), con ojos que brillan. */
public class SimpleMobRenderer<T extends Mob, M extends EntityModel<T>> extends MobRenderer<T, M> {
	private final ResourceLocation texture;

	public SimpleMobRenderer(EntityRendererProvider.Context context, M model, float shadow, String name) {
		super(context, model, shadow);
		this.texture = Ceniza.id("textures/entity/" + name + ".png");
		this.addLayer(new GlowEyesLayer<>(this, Ceniza.id("textures/entity/" + name + "_eyes.png")));
	}

	@Override
	public ResourceLocation getTextureLocation(T entity) {
		return this.texture;
	}
}
