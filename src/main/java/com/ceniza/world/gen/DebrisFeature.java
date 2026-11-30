package com.ceniza.world.gen;

import com.ceniza.world.WorldBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Restos dispersos: escombros, quemaduras, huesos, algún tronco carbonizado y, muy rara vez, restos de alguien. */
public class DebrisFeature extends Feature<NoneFeatureConfiguration> {
	public DebrisFeature(Codec<NoneFeatureConfiguration> codec) {
		super(codec);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
		WorldGenLevel level = ctx.level();
		RandomSource random = ctx.random();
		BlockPos o = ctx.origin();
		int n = 3 + random.nextInt(6);
		boolean any = false;
		for (int i = 0; i < n; i++) {
			BlockPos pos = Surface.top(level, o.getX() + random.nextInt(9) - 4, o.getZ() + random.nextInt(9) - 4);
			if (pos == null || !Surface.free(level, pos)) continue;
			int r = random.nextInt(20);
			BlockState s;
			if (r < 7) s = WorldBlocks.RUBBLE.defaultBlockState();
			else if (r < 12) s = WorldBlocks.SCORCH_MARK.defaultBlockState();
			else if (r < 14) s = Blocks.BONE_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, random.nextBoolean() ? Direction.Axis.X : Direction.Axis.Z);
			else if (r < 17) s = Blocks.COBBLESTONE.defaultBlockState();
			else if (r < 19) s = Blocks.DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, random.nextBoolean() ? Direction.Axis.X : Direction.Axis.Z);
			else s = WorldBlocks.BLOOD_STAIN.defaultBlockState();
			if (!s.canSurvive(level, pos)) continue;
			level.setBlock(pos, s, 2);
			any = true;
		}
		return any;
	}
}
