package com.ceniza.world.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Alambre de espino: frena y corta a todo lo que lo cruza, zombis incluidos. Ideal para barricadas. */
public class BarbedWireBlock extends Block {
	private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 13, 16);

	public BarbedWireBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<? extends Block> codec() {
		return simpleCodec(BarbedWireBlock::new);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		return SHAPE;
	}

	@Override
	protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
		if (!(entity instanceof LivingEntity living)) return;
		entity.makeStuckInBlock(state, new Vec3(0.35, 0.5, 0.35));
		if (!level.isClientSide && (entity.xOld != entity.getX() || entity.zOld != entity.getZ())) {
			double dx = Math.abs(entity.getX() - entity.xOld);
			double dz = Math.abs(entity.getZ() - entity.zOld);
			if (dx >= 0.003 || dz >= 0.003) {
				living.hurt(level.damageSources().cactus(), 1.5F);
			}
		}
	}
}
