package com.ceniza.gun;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Proyectil físico: granada de 40 mm, cohete, bengala, virote y arpón. */
public class GunProjectile extends ThrowableItemProjectile {
	private static final EntityDataAccessor<Byte> KIND = SynchedEntityData.defineId(GunProjectile.class, EntityDataSerializers.BYTE);
	private float damage = 4.0F;
	/** Arma que lo disparó (solo servidor, para GunEvents.HIT). */
	public GunType gunType;
	public net.minecraft.world.phys.Vec3 origin;

	public GunProjectile(EntityType<? extends GunProjectile> type, Level level) {
		super(type, level);
	}

	public GunProjectile(Level level, LivingEntity owner, GunType.Projectile kind, ItemStack item, float damage) {
		super(ModGuns.PROJECTILE, owner, level);
		this.damage = damage;
		this.entityData.set(KIND, (byte) kind.ordinal());
		setItem(item);
	}

	public GunType.Projectile kind() {
		return GunType.Projectile.values()[this.entityData.get(KIND)];
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(KIND, (byte) GunType.Projectile.GRENADE.ordinal());
	}

	@Override
	protected Item getDefaultItem() {
		return Items.IRON_NUGGET;
	}

	@Override
	protected double getDefaultGravity() {
		return switch (kind()) {
			case ROCKET -> 0.0;
			case FLARE -> 0.015;
			case BOLT -> 0.02;
			case HARPOON -> 0.035;
			default -> 0.05;
		};
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide) {
			Vec3 v = getDeltaMovement();
			switch (kind()) {
				case ROCKET -> {
					level().addParticle(ParticleTypes.FLAME, getX() - v.x * 0.5, getY() - v.y * 0.5, getZ() - v.z * 0.5, 0, 0, 0);
					level().addParticle(ParticleTypes.LARGE_SMOKE, getX() - v.x, getY() - v.y, getZ() - v.z, 0, 0.02, 0);
				}
				case FLARE -> {
					level().addParticle(ParticleTypes.FLAME, getX(), getY(), getZ(), 0, 0, 0);
					level().addParticle(ParticleTypes.SMOKE, getX(), getY(), getZ(), 0, 0.01, 0);
				}
				case GRENADE -> level().addParticle(ParticleTypes.SMOKE, getX(), getY(), getZ(), 0, 0, 0);
				default -> {
				}
			}
		} else if (tickCount > 200) {
			discard();
		} else if (kind() == GunType.Projectile.ROCKET) {
			// El cohete acelera un poco en vuelo recto.
			setDeltaMovement(getDeltaMovement().scale(1.04).normalize().scale(Math.min(3.2, getDeltaMovement().length() * 1.04)));
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult hit) {
		super.onHitEntity(hit);
		Entity target = hit.getEntity();
		Entity owner = getOwner();
		target.invulnerableTime = 0;
		boolean hurt = target.hurt(damageSources().thrown(this, owner), damage);
		if (hurt && owner instanceof net.minecraft.server.level.ServerPlayer sp && gunType != null) {
			double dist = origin != null ? origin.distanceTo(hit.getLocation()) : sp.distanceTo(target);
			GunEvents.HIT.invoker().onHit(sp, gunType, target, dist, false, damage, !target.isAlive());
		}
		if (kind() == GunType.Projectile.FLARE) {
			target.igniteForSeconds(6.0F);
		}
		if ((kind() == GunType.Projectile.HARPOON || kind() == GunType.Projectile.BOLT) && !level().isClientSide) {
			target.setDeltaMovement(target.getDeltaMovement().add(getDeltaMovement().normalize().scale(0.25)));
			dropItemMaybe(kind() == GunType.Projectile.HARPOON ? 1.0F : 0.6F);
		}
	}

	@Override
	protected void onHitBlock(BlockHitResult hit) {
		super.onHitBlock(hit);
		if (level().isClientSide) {
			return;
		}
		switch (kind()) {
			case HARPOON, BOLT -> dropItemMaybe(0.9F);
			case FLARE -> {
				BlockPos pos = hit.getBlockPos();
				((ServerLevel) level()).sendParticles(ParticleTypes.FLAME, getX(), getY(), getZ(), 20, 0.2, 0.2, 0.2, 0.02);
				// La bengala que cae atrae a los zombis hacia ella (señuelo).
				GunLogic.alertZombiesTo((ServerLevel) level(), Vec3.atCenterOf(pos), 40.0);
			}
			default -> {
			}
		}
	}

	@Override
	protected void onHit(HitResult hit) {
		super.onHit(hit);
		if (level().isClientSide) {
			return;
		}
		GunType.Projectile k = kind();
		if (k == GunType.Projectile.GRENADE || k == GunType.Projectile.ROCKET) {
			// El cohete rompe como una dinamita (radio 4); la granada de 40 mm abre un cráter pequeño (radio 2,5).
			// Con la regla mobGriefing desactivada solo hacen daño, sin romper bloques.
			float radius = k == GunType.Projectile.ROCKET ? 4.0F : 2.5F;
			boolean grief = level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING);
			level().explode(this, getX(), getY(), getZ(), radius, grief ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.NONE);
			level().playSound(null, getX(), getY(), getZ(), ModSounds.EXPLOSION, net.minecraft.sounds.SoundSource.BLOCKS,
				k == GunType.Projectile.ROCKET ? 6.0F : 4.0F, 0.55F + random.nextFloat() * 0.1F);
			GunLogic.alertZombiesTo((ServerLevel) level(), position(), 64.0);
		}
		discard();
	}

	private void dropItemMaybe(float chance) {
		boolean creative = getOwner() instanceof Player p && p.getAbilities().instabuild;
		if (!creative && random.nextFloat() < chance) {
			spawnAtLocation(getItem().copyWithCount(1));
		}
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putFloat("Damage", damage);
		tag.putByte("Kind", this.entityData.get(KIND));
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		damage = tag.getFloat("Damage");
		this.entityData.set(KIND, tag.getByte("Kind"));
	}
}
