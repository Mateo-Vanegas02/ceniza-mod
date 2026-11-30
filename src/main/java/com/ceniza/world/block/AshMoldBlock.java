package com.ceniza.world.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Moho Ceniza: tierra colonizada por el hongo. Mata la hierba que crece encima, suelta esporas
 * y cura a los no muertos que lo pisan. Solo avanza alrededor de un Corazón de moho.
 */
public class AshMoldBlock extends Block {
	public AshMoldBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<? extends Block> codec() {
		return simpleCodec(AshMoldBlock::new);
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		BlockState above = level.getBlockState(pos.above());
		if (above.isSolidRender(level, pos.above())) {
			level.setBlockAndUpdate(pos, Blocks.DIRT.defaultBlockState());
		}
	}

	@Override
	public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
		if (!level.isClientSide && entity instanceof LivingEntity living && living.getType().is(EntityTypeTags.UNDEAD)
			&& living.tickCount % 40 == 0 && !living.hasEffect(MobEffects.REGENERATION)) {
			living.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0));
		}
		super.stepOn(level, pos, state, entity);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (random.nextInt(8) == 0 && level.getBlockState(pos.above()).isAir()) {
			level.addParticle(ParticleTypes.MYCELIUM, pos.getX() + random.nextDouble(), pos.getY() + 1.05, pos.getZ() + random.nextDouble(), 0, 0, 0);
		}
	}
}
