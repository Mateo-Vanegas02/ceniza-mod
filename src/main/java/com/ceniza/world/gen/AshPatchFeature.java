package com.ceniza.world.gen;

import com.ceniza.world.WorldBlocks;
import com.ceniza.world.block.AshLayerBlock;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Manto de ceniza: una mancha irregular de capas de ceniza, más gruesa en el centro. */
public class AshPatchFeature extends Feature<NoneFeatureConfiguration> {
	public AshPatchFeature(Codec<NoneFeatureConfiguration> codec) {
		super(codec);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
		WorldGenLevel level = ctx.level();
		RandomSource random = ctx.random();
		BlockPos o = ctx.origin();
		int radius = 3 + random.nextInt(5);
		boolean any = false;
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				double d = Math.sqrt(dx * dx + dz * dz) / radius;
				if (d > 1.0 - random.nextFloat() * 0.35) continue;
				BlockPos pos = Surface.top(level, o.getX() + dx, o.getZ() + dz);
				if (pos == null || !Surface.free(level, pos)) continue;
				BlockState ground = level.getBlockState(pos.below());
				if (ground.is(BlockTags.LEAVES) || ground.is(Blocks.ICE)) continue;
				int layers = d < 0.35 ? 2 + random.nextInt(3) : d < 0.7 ? 1 + random.nextInt(2) : 1;
				BlockState ash = WorldBlocks.ASH_LAYER.defaultBlockState().setValue(AshLayerBlock.LAYERS, layers);
				if (!ash.canSurvive(level, pos)) continue;
				if (ground.is(Blocks.GRASS_BLOCK) && random.nextInt(3) == 0) {
					level.setBlock(pos.below(), Blocks.COARSE_DIRT.defaultBlockState(), 2);
				}
				level.setBlock(pos, ash, 2);
				any = true;
			}
		}
		return any;
	}
}
