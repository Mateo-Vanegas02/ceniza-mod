package com.ceniza.world.block;

import java.util.List;

import com.ceniza.entity.ModEntities;
import com.ceniza.entity.MutationGate;
import com.ceniza.world.WorldBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class MoldHeartBlockEntity extends BlockEntity {
	/** Radio máximo hasta donde el corazón extiende el moho. */
	public static final int SPREAD_RADIUS = 8;
	/** Máximo de monstruos alrededor antes de dejar de generar. */
	private static final int MAX_NEARBY = 6;

	private int spreadCooldown = 40;
	private int spawnCooldown = 100;

	public MoldHeartBlockEntity(BlockPos pos, BlockState state) {
		super(WorldBlocks.MOLD_HEART_BE, pos, state);
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, MoldHeartBlockEntity heart) {
		if (!(level instanceof ServerLevel server)) return;
		RandomSource random = server.random;
		if (--heart.spreadCooldown <= 0) {
			heart.spreadCooldown = 60 + random.nextInt(100);
			spread(server, pos, random);
			heart.setChanged();
		}
		if (--heart.spawnCooldown <= 0) {
			boolean night = server.isNight();
			heart.spawnCooldown = night ? 260 + random.nextInt(260) : 700 + random.nextInt(500);
			if (server.getDifficulty() != Difficulty.PEACEFUL) trySpawn(server, pos, random);
			heart.setChanged();
		}
	}

	private static void spread(ServerLevel level, BlockPos heart, RandomSource random) {
		for (int attempt = 0; attempt < 3; attempt++) {
			int dx = random.nextInt(SPREAD_RADIUS * 2 + 1) - SPREAD_RADIUS;
			int dz = random.nextInt(SPREAD_RADIUS * 2 + 1) - SPREAD_RADIUS;
			if (dx * dx + dz * dz > SPREAD_RADIUS * SPREAD_RADIUS) continue;
			for (int dy = 3; dy >= -4; dy--) {
				BlockPos p = heart.offset(dx, dy, dz);
				BlockState s = level.getBlockState(p);
				BlockPos up = p.above();
				BlockState above = level.getBlockState(up);
				if (s.is(BlockTags.DIRT) && !s.is(WorldBlocks.ASH_MOLD) && !above.isSolidRender(level, up)) {
					level.setBlockAndUpdate(p, WorldBlocks.ASH_MOLD.defaultBlockState());
					return;
				}
				if (s.is(WorldBlocks.ASH_MOLD) && above.isAir() && random.nextInt(5) == 0) {
					level.setBlockAndUpdate(up, WorldBlocks.MOLD_GROWTH.defaultBlockState());
					return;
				}
				if (s.is(WorldBlocks.ASH_MOLD)) break;
			}
		}
	}

	private static void trySpawn(ServerLevel level, BlockPos heart, RandomSource random) {
		Player near = level.getNearestPlayer(heart.getX() + 0.5, heart.getY() + 0.5, heart.getZ() + 0.5, 24, EntitySelector.NO_CREATIVE_OR_SPECTATOR);
		if (near == null) return;
		List<Monster> around = level.getEntitiesOfClass(Monster.class, new AABB(heart).inflate(16));
		if (around.size() >= MAX_NEARBY) return;
		int count = 1 + (level.isNight() && random.nextInt(3) == 0 ? 1 : 0);
		for (int i = 0; i < count; i++) {
			EntityType<?> type = pick(level, heart, random);
			BlockPos at = findSpot(level, heart, random);
			if (at == null) return;
			Entity e = type.create(level);
			if (e == null) return;
			e.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, random.nextFloat() * 360F, 0);
			if (e instanceof Mob mob) {
				mob.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.SPAWNER, null);
			}
			level.addFreshEntityWithPassengers(e);
			level.sendParticles(ParticleTypes.ASH, at.getX() + 0.5, at.getY() + 0.2, at.getZ() + 0.5, 30, 0.4, 0.2, 0.4, 0.02);
			level.sendParticles(MoldHeartBlock.SPORE, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 20, 0.3, 0.5, 0.3, 0.01);
			level.playSound(null, at, SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 1.2F, 0.6F);
		}
	}

	private static EntityType<?> pick(ServerLevel level, BlockPos pos, RandomSource random) {
		// Las mutaciones del moho solo salen si la amenaza del mundo ya lo permite.
		if (random.nextInt(8) == 0 && MutationGate.allows(ModEntities.INFESTED, level, pos, random)) return ModEntities.INFESTED;
		if (random.nextInt(14) == 0 && MutationGate.allows(ModEntities.BROOD, level, pos, random)) return ModEntities.BROOD;
		int r = random.nextInt(10);
		if (r < 5) return ModEntities.WALKER;
		if (r < 8) return ModEntities.CRAWLER;
		return ModEntities.RUNNER;
	}

	private static BlockPos findSpot(ServerLevel level, BlockPos heart, RandomSource random) {
		for (int attempt = 0; attempt < 10; attempt++) {
			int dx = random.nextInt(11) - 5;
			int dz = random.nextInt(11) - 5;
			if (Math.abs(dx) < 2 && Math.abs(dz) < 2) continue;
			for (int dy = 3; dy >= -3; dy--) {
				BlockPos p = heart.offset(dx, dy, dz);
				if (level.getBlockState(p.below()).isFaceSturdy(level, p.below(), net.minecraft.core.Direction.UP)
					&& level.getBlockState(p).getCollisionShape(level, p).isEmpty()
					&& level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty()
					&& level.getFluidState(p).isEmpty()) {
					return p;
				}
			}
		}
		return null;
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putInt("SpreadCooldown", spreadCooldown);
		tag.putInt("SpawnCooldown", spawnCooldown);
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		spreadCooldown = tag.getInt("SpreadCooldown");
		spawnCooldown = tag.getInt("SpawnCooldown");
	}
}
