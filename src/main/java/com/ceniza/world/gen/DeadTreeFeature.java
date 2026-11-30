package com.ceniza.world.gen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Árbol muerto: tronco desnudo y retorcido, sin hojas, con ramas secas. */
public class DeadTreeFeature extends Feature<NoneFeatureConfiguration> {
	private static final Block[] LOGS = {Blocks.DARK_OAK_LOG, Blocks.DARK_OAK_LOG, Blocks.OAK_LOG, Blocks.SPRUCE_LOG, Blocks.STRIPPED_DARK_OAK_LOG};

	public DeadTreeFeature(Codec<NoneFeatureConfiguration> codec) {
		super(codec);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
		WorldGenLevel level = ctx.level();
		RandomSource random = ctx.random();
		BlockPos base = Surface.top(level, ctx.origin().getX(), ctx.origin().getZ());
		if (base == null) return false;
		BlockState ground = level.getBlockState(base.below());
		if (!ground.is(BlockTags.DIRT) && !ground.is(BlockTags.SAND)) return false;
		Block log = LOGS[random.nextInt(LOGS.length)];
		int height = 4 + random.nextInt(5);
		for (int y = 0; y < height; y++) {
			if (!Surface.free(level, base.above(y))) {
				height = y;
				break;
			}
		}
		if (height < 3) return false;
		for (int y = 0; y < height; y++) {
			level.setBlock(base.above(y), log.defaultBlockState(), 2);
		}
		int branches = 1 + random.nextInt(3);
		for (int b = 0; b < branches; b++) {
			Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
			BlockPos p = base.above(height - 1 - random.nextInt(Math.max(1, height / 2)));
			int len = 1 + random.nextInt(3);
			for (int i = 0; i < len; i++) {
				p = p.relative(dir);
				if (random.nextInt(3) == 0) p = p.above();
				if (!Surface.free(level, p)) break;
				level.setBlock(p, log.defaultBlockState().setValue(RotatedPillarBlock.AXIS, dir.getAxis()), 2);
			}
		}
		return true;
	}
}
