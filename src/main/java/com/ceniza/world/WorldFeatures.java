package com.ceniza.world;

import com.ceniza.Ceniza;
import com.ceniza.world.gen.AshPatchFeature;
import com.ceniza.world.gen.DeadTreeFeature;
import com.ceniza.world.gen.DebrisFeature;
import com.ceniza.world.gen.MoldPatchFeature;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/** Rasgos del terreno: mantos de ceniza, escombros, árboles muertos y manchas de moho. */
public final class WorldFeatures {
	private WorldFeatures() {
	}

	public static void register() {
		feature("ash_patch", new AshPatchFeature(NoneFeatureConfiguration.CODEC));
		feature("debris", new DebrisFeature(NoneFeatureConfiguration.CODEC));
		feature("dead_tree", new DeadTreeFeature(NoneFeatureConfiguration.CODEC));
		feature("mold_patch", new MoldPatchFeature(NoneFeatureConfiguration.CODEC));

		BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.TOP_LAYER_MODIFICATION, placed("ash_patch"));
		BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.VEGETAL_DECORATION, placed("debris"));
		BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.VEGETAL_DECORATION, placed("dead_tree"));
		BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.VEGETAL_DECORATION, placed("mold_patch"));
	}

	private static void feature(String id, Feature<NoneFeatureConfiguration> f) {
		Registry.register(BuiltInRegistries.FEATURE, Ceniza.id(id), f);
	}

	private static ResourceKey<PlacedFeature> placed(String id) {
		return ResourceKey.create(Registries.PLACED_FEATURE, Ceniza.id(id));
	}
}
