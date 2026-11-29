package com.ceniza.client.render;

import com.ceniza.Ceniza;
import com.ceniza.entity.ModEntities;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

/** Registro de capas de modelo y renderers de todas las divisiones. Llamar desde CenizaClient. */
public final class ModEntityRenderers {
	public static final ModelLayerLocation WALKER = layer("walker");
	public static final ModelLayerLocation RUNNER = layer("runner");
	public static final ModelLayerLocation BRUTE = layer("brute");
	public static final ModelLayerLocation BLOATER = layer("bloater");
	public static final ModelLayerLocation CRAWLER = layer("crawler");
	public static final ModelLayerLocation WINGED = layer("winged");
	public static final ModelLayerLocation SPITTER = layer("spitter");
	public static final ModelLayerLocation SCREAMER = layer("screamer");
	public static final ModelLayerLocation STALKER = layer("stalker");

	private ModEntityRenderers() {
	}

	private static ModelLayerLocation layer(String name) {
		return new ModelLayerLocation(Ceniza.id(name), "main");
	}

	public static void register() {
		EntityModelLayerRegistry.registerModelLayer(WALKER, DivisionModelLayers::walker);
		EntityModelLayerRegistry.registerModelLayer(RUNNER, DivisionModelLayers::runner);
		EntityModelLayerRegistry.registerModelLayer(BRUTE, DivisionModelLayers::brute);
		EntityModelLayerRegistry.registerModelLayer(BLOATER, DivisionModelLayers::bloater);
		EntityModelLayerRegistry.registerModelLayer(CRAWLER, DivisionModelLayers::crawler);
		EntityModelLayerRegistry.registerModelLayer(WINGED, DivisionModelLayers::winged);
		EntityModelLayerRegistry.registerModelLayer(SPITTER, DivisionModelLayers::spitter);
		EntityModelLayerRegistry.registerModelLayer(SCREAMER, DivisionModelLayers::screamer);
		EntityModelLayerRegistry.registerModelLayer(STALKER, DivisionModelLayers::stalker);

		EntityRendererRegistry.register(ModEntities.WALKER, WalkerZombieRenderer::new);
		EntityRendererRegistry.register(ModEntities.RUNNER, ctx -> new DivisionZombieRenderer<>(ctx, RUNNER, "runner", 1.0F));
		EntityRendererRegistry.register(ModEntities.BRUTE, ctx -> new DivisionZombieRenderer<>(ctx, BRUTE, "brute", 1.3F));
		EntityRendererRegistry.register(ModEntities.BLOATER, ctx -> new DivisionZombieRenderer<>(ctx, BLOATER, "bloater", 1.15F));
		EntityRendererRegistry.register(ModEntities.SPITTER, ctx -> new DivisionZombieRenderer<>(ctx, SPITTER, "spitter", 1.0F));
		EntityRendererRegistry.register(ModEntities.SCREAMER, ctx -> new DivisionZombieRenderer<>(ctx, SCREAMER, "screamer", 1.0F));
		EntityRendererRegistry.register(ModEntities.CRAWLER,
			ctx -> new SimpleMobRenderer<>(ctx, new CrawlerModel(ctx.bakeLayer(CRAWLER)), 0.6F, "crawler"));
		EntityRendererRegistry.register(ModEntities.WINGED,
			ctx -> new SimpleMobRenderer<>(ctx, new WingedModel(ctx.bakeLayer(WINGED)), 0.5F, "winged"));
		EntityRendererRegistry.register(ModEntities.STALKER,
			ctx -> new SimpleMobRenderer<>(ctx, new StalkerModel(ctx.bakeLayer(STALKER)), 0.7F, "stalker"));
		EntityRendererRegistry.register(ModEntities.ACID_SPIT, ThrownItemRenderer::new);
	}
}
