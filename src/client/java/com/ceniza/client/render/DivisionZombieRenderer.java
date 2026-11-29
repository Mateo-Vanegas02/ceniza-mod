package com.ceniza.client.render;

import com.ceniza.Ceniza;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.AbstractZombieRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Zombie;

/** Renderer común de las divisiones humanoides: textura HD + capa de ojos que brillan en la oscuridad. */
public class DivisionZombieRenderer<T extends Zombie> extends AbstractZombieRenderer<T, DivisionZombieModel<T>> {
	private final ResourceLocation texture;
	private final float scale;

	public DivisionZombieRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer, String name, float scale) {
		super(context,
			new DivisionZombieModel<>(context.bakeLayer(layer)),
			new DivisionZombieModel<>(context.bakeLayer(ModelLayers.ZOMBIE_INNER_ARMOR)),
			new DivisionZombieModel<>(context.bakeLayer(ModelLayers.ZOMBIE_OUTER_ARMOR)));
		this.texture = Ceniza.id("textures/entity/" + name + ".png");
		this.scale = scale;
		this.shadowRadius = 0.5F * scale;
		this.addLayer(new GlowEyesLayer<>(this, Ceniza.id("textures/entity/" + name + "_eyes.png")));
	}

	@Override
	protected void scale(T entity, PoseStack poseStack, float partialTick) {
		poseStack.scale(this.scale, this.scale, this.scale);
	}

	@Override
	public ResourceLocation getTextureLocation(Zombie entity) {
		return this.texture;
	}
}
