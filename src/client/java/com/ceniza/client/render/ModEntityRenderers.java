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
	public static final ModelLayerLocation INFESTED = layer("infested");
	public static final ModelLayerLocation FLAYED = layer("flayed");
	public static final ModelLayerLocation COLOSSUS = layer("colossus");
	public static final ModelLayerLocation BROOD = layer("brood");
	public static final ModelLayerLocation CENTIPEDE = layer("centipede");
	public static final ModelLayerLocation HARPY = layer("harpy");
	public static final ModelLayerLocation VOMITER = layer("vomiter");
	public static final ModelLayerLocation BANSHEE = layer("banshee");
	public static final ModelLayerLocation ALPHA_STALKER = layer("alpha_stalker");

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
		EntityModelLayerRegistry.registerModelLayer(INFESTED, DivisionModelLayers::infested);
		EntityModelLayerRegistry.registerModelLayer(FLAYED, DivisionModelLayers::flayed);
		EntityModelLayerRegistry.registerModelLayer(COLOSSUS, DivisionModelLayers::colossus);
		EntityModelLayerRegistry.registerModelLayer(BROOD, DivisionModelLayers::brood);
		EntityModelLayerRegistry.registerModelLayer(CENTIPEDE, DivisionModelLayers::centipede);
		EntityModelLayerRegistry.registerModelLayer(HARPY, DivisionModelLayers::harpy);
		EntityModelLayerRegistry.registerModelLayer(VOMITER, DivisionModelLayers::vomiter);
		EntityModelLayerRegistry.registerModelLayer(BANSHEE, DivisionModelLayers::banshee);
		EntityModelLayerRegistry.registerModelLayer(ALPHA_STALKER, DivisionModelLayers::alpha_stalker);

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
		// mutaciones: mismo modelo animado que su base, con su propia geometría y textura
		EntityRendererRegistry.register(ModEntities.INFESTED, ctx -> new DivisionZombieRenderer<>(ctx, INFESTED, "infested", 1.0F));
		EntityRendererRegistry.register(ModEntities.FLAYED, ctx -> new DivisionZombieRenderer<>(ctx, FLAYED, "flayed", 1.0F));
		EntityRendererRegistry.register(ModEntities.COLOSSUS, ctx -> new DivisionZombieRenderer<>(ctx, COLOSSUS, "colossus", 1.65F));
		EntityRendererRegistry.register(ModEntities.BROOD, ctx -> new DivisionZombieRenderer<>(ctx, BROOD, "brood", 1.2F));
		EntityRendererRegistry.register(ModEntities.VOMITER, ctx -> new DivisionZombieRenderer<>(ctx, VOMITER, "vomiter", 1.0F));
		EntityRendererRegistry.register(ModEntities.BANSHEE, ctx -> new DivisionZombieRenderer<>(ctx, BANSHEE, "banshee", 1.0F));
		EntityRendererRegistry.register(ModEntities.CENTIPEDE,
			ctx -> new SimpleMobRenderer<>(ctx, new CrawlerModel(ctx.bakeLayer(CENTIPEDE)), 0.6F, "centipede", 1.1F));
		EntityRendererRegistry.register(ModEntities.HARPY,
			ctx -> new SimpleMobRenderer<>(ctx, new WingedModel(ctx.bakeLayer(HARPY)), 0.5F, "harpy", 1.1F));
		EntityRendererRegistry.register(ModEntities.ALPHA_STALKER,
			ctx -> new SimpleMobRenderer<>(ctx, new StalkerModel(ctx.bakeLayer(ALPHA_STALKER)), 0.7F, "alpha_stalker", 1.15F));
		EntityRendererRegistry.register(ModEntities.ACID_SPIT, ThrownItemRenderer::new);
	}
}
