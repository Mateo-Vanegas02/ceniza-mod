package com.ceniza.world.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3f;

/** Bidón tóxico: rezuma vapor verde. Si lo rompes, suelta una nube venenosa. */
public class ToxicBarrelBlock extends Block {
	private static final DustParticleOptions FUME = new DustParticleOptions(new Vector3f(0.55F, 0.9F, 0.2F), 0.8F);
	private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 15, 14);

	public ToxicBarrelBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<? extends Block> codec() {
		return simpleCodec(ToxicBarrelBlock::new);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		return SHAPE;
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide && !player.isCreative()) {
			AreaEffectCloud cloud = new AreaEffectCloud(level, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5);
			cloud.setRadius(2.8F);
			cloud.setRadiusOnUse(-0.3F);
			cloud.setWaitTime(5);
			cloud.setDuration(220);
			cloud.setRadiusPerTick(-cloud.getRadius() / cloud.getDuration());
			cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 0));
			cloud.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160, 0));
			level.addFreshEntity(cloud);
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (random.nextInt(3) == 0) {
			level.addParticle(FUME, pos.getX() + 0.35 + random.nextDouble() * 0.3, pos.getY() + 1.0, pos.getZ() + 0.35 + random.nextDouble() * 0.3,
				0, 0.04, 0);
		}
	}
}
