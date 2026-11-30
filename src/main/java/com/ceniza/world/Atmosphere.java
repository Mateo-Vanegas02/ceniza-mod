package com.ceniza.world;

import com.ceniza.Ceniza;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.biome.AmbientParticleSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;

/**
 * Atmósfera del fin del mundo en la superficie: cielo y niebla desaturados y grisáceos,
 * agua turbia, follaje apagado y ceniza que cae lentamente en todos los biomas.
 */
public final class Atmosphere {
	/** Probabilidad de partícula ambiental de ceniza (los Deltas de basalto usan 0.118). */
	private static final float ASH_DENSITY = 0.0045F;

	private Atmosphere() {
	}

	public static void register() {
		BiomeModifications.create(Ceniza.id("ash_atmosphere")).add(ModificationPhase.POST_PROCESSING, BiomeSelectors.foundInOverworld(),
			(selection, ctx) -> {
				BiomeSpecialEffects fx = selection.getBiome().getSpecialEffects();
				var effects = ctx.getEffects();
				effects.setSkyColor(ashen(fx.getSkyColor(), 0.55F, 0.80F));
				effects.setFogColor(ashen(fx.getFogColor(), 0.50F, 0.86F));
				effects.setWaterColor(murky(fx.getWaterColor()));
				effects.setWaterFogColor(murky(fx.getWaterFogColor()));
				fx.getGrassColorOverride().ifPresent(c -> effects.setGrassColor(ashen(c, 0.35F, 0.9F)));
				fx.getFoliageColorOverride().ifPresent(c -> effects.setFoliageColor(ashen(c, 0.35F, 0.9F)));
				if (fx.getAmbientParticleSettings().isEmpty()) {
					effects.setParticleConfig(new AmbientParticleSettings(ParticleTypes.WHITE_ASH, ASH_DENSITY));
				}
			});
	}

	/** Mezcla el color con su gris (desatura) y lo oscurece un poco. */
	static int ashen(int rgb, float desat, float bright) {
		int r = (rgb >> 16) & 255, g = (rgb >> 8) & 255, b = rgb & 255;
		float l = 0.299F * r + 0.587F * g + 0.114F * b;
		r = clamp((r + (l - r) * desat) * bright);
		g = clamp((g + (l - g) * desat) * bright);
		b = clamp((b + (l - b) * desat) * bright);
		return (r << 16) | (g << 8) | b;
	}

	/** Agua turbia: tira hacia un verde grisáceo. */
	static int murky(int rgb) {
		int r = (rgb >> 16) & 255, g = (rgb >> 8) & 255, b = rgb & 255;
		r = clamp(r * 0.55F + 0x4A * 0.45F);
		g = clamp(g * 0.55F + 0x5A * 0.45F);
		b = clamp(b * 0.55F + 0x48 * 0.45F);
		return (r << 16) | (g << 8) | b;
	}

	private static int clamp(float v) {
		return Math.max(0, Math.min(255, Math.round(v)));
	}
}
