package com.ceniza.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/**
 * Hinchado: barriga llena de esporas de Moho Ceniza. Si te alcanza se infla y revienta
 * (sin romper bloques) dejando una nube de veneno y náusea. Al morir también suelta la nube.
 */
public class BloaterZombie extends DivisionZombie {
	private static final int FUSE = 30;
	private int swell;

	public BloaterZombie(EntityType<? extends Zombie> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Zombie.createAttributes()
			.add(Attributes.MAX_HEALTH, 34.0)
			.add(Attributes.MOVEMENT_SPEED, 0.19)
			.add(Attributes.ATTACK_DAMAGE, 2.0);
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide() || !this.isAlive()) {
			return;
		}
		LivingEntity target = this.getTarget();
		if (target != null && this.distanceToSqr(target) < 6.25) {
			if (this.swell == 0) {
				this.playSound(SoundEvents.CREEPER_PRIMED, 1.0F, 0.5F);
			}
			this.swell++;
			if (this.swell >= FUSE) {
				this.burst();
			}
		} else if (this.swell > 0) {
			this.swell--;
		}
	}

	private void burst() {
		this.level().explode(this, this.getX(), this.getY(), this.getZ(), 2.5F, Level.ExplosionInteraction.NONE);
		this.release();
		this.discard();
	}

	/** Lo que suelta al reventar o morir. La Incubadora además suelta crías. */
	protected void release() {
		this.spawnSporeCloud();
	}

	protected void spawnSporeCloud() {
		AreaEffectCloud cloud = new AreaEffectCloud(this.level(), this.getX(), this.getY(), this.getZ());
		cloud.setRadius(3.0F);
		cloud.setRadiusOnUse(-0.3F);
		cloud.setWaitTime(5);
		cloud.setDuration(140);
		cloud.setRadiusPerTick(-cloud.getRadius() / cloud.getDuration());
		cloud.setParticle(ParticleTypes.ASH);
		cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
		cloud.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160, 0));
		this.level().addFreshEntity(cloud);
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
		if (!this.level().isClientSide()) {
			this.release();
		}
	}

	@Override
	protected void onHit(LivingEntity target) {
		this.afflict(target, MobEffects.POISON, 100, 0);
	}

	@Override
	protected ZombieSounds.Voice voice() {
		return ZombieSounds.BLOATER;
	}

	@Override
	protected int experience() {
		return 12;
	}
}
