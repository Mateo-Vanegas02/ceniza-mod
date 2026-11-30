package com.ceniza.world.gen;

import com.ceniza.world.WorldBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Mancha de moho latente: tierra gris con brotes y huesos. No tiene corazón, así que no crece. */
public class MoldPatchFeature extends Feature<NoneFeatureConfiguration> {
	public MoldPatchFeature(Codec<NoneFeatureConfiguration> codec) {
		super(codec);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
		WorldGenLevel level = ctx.level();
		RandomSource random = ctx.random();
		BlockPos o = ctx.origin();
		int radius = 2 + random.nextInt(3);
		boolean any = false;
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				if (dx * dx + dz * dz > radius * radius + random.nextInt(3)) continue;
				BlockPos pos = Surface.top(level, o.getX() + dx, o.getZ() + dz);
				if (pos == null) continue;
				BlockPos g = pos.below();
				if (!level.getBlockState(g).is(BlockTags.DIRT)) continue;
				level.setBlock(g, WorldBlocks.ASH_MOLD.defaultBlockState(), 2);
				if (!Surface.free(level, pos)) continue;
				int r = random.nextInt(10);
				if (r < 3) level.setBlock(pos, WorldBlocks.MOLD_GROWTH.defaultBlockState(), 2);
				else if (r < 4 || !level.getBlockState(pos).isAir()) level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
				any = true;
			}
		}
		return any;
	}
}
