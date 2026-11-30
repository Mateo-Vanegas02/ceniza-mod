package com.ceniza.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ceniza.Ceniza;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** Renderer para divisiones con modelo no humanoide (reptante, alado, acechador), con ojos que brillan. */
public class SimpleMobRenderer<T extends Mob, M extends EntityModel<T>> extends MobRenderer<T, M> {
	private final ResourceLocation texture;
	private final float scale;

	public SimpleMobRenderer(EntityRendererProvider.Context context, M model, float shadow, String name) {
		this(context, model, shadow, name, 1.0F);
	}

	public SimpleMobRenderer(EntityRendererProvider.Context context, M model, float shadow, String name, float scale) {
		super(context, model, shadow * scale);
		this.scale = scale;
		this.texture = Ceniza.id("textures/entity/" + name + ".png");
		this.addLayer(new GlowEyesLayer<>(this, Ceniza.id("textures/entity/" + name + "_eyes.png")));
	}

	@Override
	protected void scale(T entity, PoseStack poseStack, float partialTick) {
		if (this.scale != 1.0F) {
			poseStack.scale(this.scale, this.scale, this.scale);
		}
	}

	@Override
	public ResourceLocation getTextureLocation(T entity) {
		return this.texture;
	}
}
