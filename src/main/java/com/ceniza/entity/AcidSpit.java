package com.ceniza.entity;

import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** Escupitajo de bilis ácida del Escupidor: quema (marchitamiento) y deja un charco de vómito. */
public class AcidSpit extends ThrowableItemProjectile {
	private static final byte HIT_EVENT = 3;

	public AcidSpit(EntityType<? extends AcidSpit> type, Level level) {
		super(type, level);
	}

	public AcidSpit(Level level, LivingEntity owner) {
		super(ModEntities.ACID_SPIT, owner, level);
	}

	@Override
	protected Item getDefaultItem() {
		return Items.SLIME_BALL;
	}

	@Override
	protected double getDefaultGravity() {
		return 0.04;
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide()) {
			this.level().addParticle(ParticleTypes.ITEM_SLIME, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
		}
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id == HIT_EVENT) {
			ItemParticleOption particle = new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.SLIME_BALL));
			for (int i = 0; i < 12; i++) {
				this.level().addParticle(particle, this.getX(), this.getY(), this.getZ(),
					(this.random.nextDouble() - 0.5) * 0.3, this.random.nextDouble() * 0.25, (this.random.nextDouble() - 0.5) * 0.3);
			}
		} else {
			super.handleEntityEvent(id);
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult result) {
		super.onHitEntity(result);
		Entity target = result.getEntity();
		Entity owner = this.getOwner();
		if (owner instanceof SpitterZombie && target instanceof SpitterZombie) {
			return;
		}
		if (target.hurt(this.damageSources().thrown(this, owner), 4.0F) && target instanceof LivingEntity living) {
			int seconds = switch (this.level().getDifficulty()) {
				case PEACEFUL, EASY -> 3;
				case NORMAL -> 5;
				case HARD -> 8;
			};
			living.addEffect(new MobEffectInstance(MobEffects.WITHER, seconds * 20, 0), owner);
			living.addEffect(new MobEffectInstance(MobEffects.HUNGER, seconds * 20, 1), owner);
		}
	}

	@Override
	protected void onHit(HitResult result) {
		super.onHit(result);
		if (!this.level().isClientSide()) {
			this.level().broadcastEntityEvent(this, HIT_EVENT);
			this.discard();
		}
	}
}
