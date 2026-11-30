package com.ceniza.world.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Capa de ceniza: se apila como la nieve pero no se derrite. A veces levanta polvo gris. */
public class AshLayerBlock extends SnowLayerBlock {
	public static final MapCodec<AshLayerBlock> ASH_CODEC = simpleCodec(AshLayerBlock::new);

	public AshLayerBlock(Properties properties) {
		super(properties);
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	@Override
	public MapCodec<SnowLayerBlock> codec() {
		return (MapCodec) ASH_CODEC;
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		// La ceniza no se derrite.
	}

	@Override
	protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
		return Mining.adjust(super.getDestroyProgress(state, player, level, pos), player, ItemTags.SHOVELS);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (random.nextInt(60) == 0) {
			level.addParticle(ParticleTypes.WHITE_ASH, pos.getX() + random.nextDouble(), pos.getY() + 0.2, pos.getZ() + random.nextDouble(), 0, 0.02, 0);
		}
	}
}
