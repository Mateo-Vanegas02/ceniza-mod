package com.ceniza.world.block;

import com.ceniza.world.WorldBlocks;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Brote de moho: tallos fúngicos con un brillo tenue que sueltan esporas. */
public class MoldGrowthBlock extends BushBlock {
	private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 13, 13);

	public MoldGrowthBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<? extends BushBlock> codec() {
		return simpleCodec(MoldGrowthBlock::new);
	}

	@Override
	protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
		return state.is(WorldBlocks.ASH_MOLD) || state.is(BlockTags.DIRT) || state.is(WorldBlocks.ASH_BLOCK);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		return SHAPE;
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (random.nextInt(4) == 0) {
			level.addParticle(MoldHeartBlock.SPORE, pos.getX() + 0.3 + random.nextDouble() * 0.4, pos.getY() + 0.8,
				pos.getZ() + 0.3 + random.nextDouble() * 0.4, 0, 0.01, 0);
		}
	}
}
