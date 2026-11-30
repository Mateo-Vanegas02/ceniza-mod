package com.ceniza.world.block;

import com.ceniza.world.WorldBlocks;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3f;

/**
 * Corazón de moho: el órgano que alimenta un nido. Mientras late, extiende el Moho Ceniza
 * a su alrededor (radio limitado) y hace brotar zombis cuando hay supervivientes cerca.
 * Destruirlo es la única forma de limpiar la zona.
 */
public class MoldHeartBlock extends BaseEntityBlock {
	public static final DustParticleOptions SPORE = new DustParticleOptions(new Vector3f(0.78F, 0.46F, 0.30F), 0.7F);
	public static final DustParticleOptions EMBER = new DustParticleOptions(new Vector3f(0.95F, 0.32F, 0.10F), 1.0F);
	private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 14, 15);

	public MoldHeartBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return simpleCodec(MoldHeartBlock::new);
	}

	@Override
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		return SHAPE;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new MoldHeartBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return level.isClientSide ? null : createTickerHelper(type, WorldBlocks.MOLD_HEART_BE, MoldHeartBlockEntity::serverTick);
	}

	@Override
	protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
		return Mining.adjust(super.getDestroyProgress(state, player, level, pos), player, ItemTags.AXES);
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (level instanceof ServerLevel server) {
			server.playSound(null, pos, SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.BLOCKS, 1.4F, 0.6F);
			server.sendParticles(EMBER, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 40, 0.6, 0.6, 0.6, 0.02);
			server.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 15, 0.4, 0.4, 0.4, 0.01);
			if (player instanceof net.minecraft.server.level.ServerPlayer sp && !sp.isCreative()) {
				com.ceniza.world.WorldEvents.MOLD_CORE_DESTROYED.invoker().onMoldCoreDestroyed(sp, pos.immutable());
			}
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		// Latido: cada ~1,5 s una bocanada de esporas y brasas.
		if (level.getGameTime() % 30 < 2) {
			for (int i = 0; i < 3; i++) {
				level.addParticle(EMBER, pos.getX() + 0.2 + random.nextDouble() * 0.6, pos.getY() + 0.9, pos.getZ() + 0.2 + random.nextDouble() * 0.6,
					0, 0.05, 0);
			}
		}
		if (random.nextInt(3) == 0) {
			level.addParticle(SPORE, pos.getX() + random.nextDouble() * 3 - 1, pos.getY() + 0.5 + random.nextDouble() * 1.5,
				pos.getZ() + random.nextDouble() * 3 - 1, 0, 0.01, 0);
		}
		if (random.nextInt(80) == 0) {
			level.playLocalSound(pos, SoundEvents.WARDEN_HEARTBEAT, SoundSource.BLOCKS, 0.6F, 0.7F, false);
		}
	}
}
