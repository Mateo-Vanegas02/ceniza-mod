package com.ceniza.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/**
 * Mutación del Errante: "Infestado". El Moho Ceniza ya le gobierna el cuerpo: setas que brillan
 * le salen de la espalda y la cabeza. Se regenera poco a poco, su mordisco envenena
 * y al morir revienta en una nube de esporas.
 */
public class InfestedZombie extends WalkerZombie {
	public InfestedZombie(EntityType<? extends Zombie> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createMutantAttributes() {
		return Zombie.createAttributes()
			.add(Attributes.MAX_HEALTH, 44.0)
			.add(Attributes.MOVEMENT_SPEED, 0.26)
			.add(Attributes.ATTACK_DAMAGE, 6.0)
			.add(Attributes.ARMOR, 4.0)
			.add(Attributes.FOLLOW_RANGE, 40.0)
			.add(Attributes.KNOCKBACK_RESISTANCE, 0.4);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level().isClientSide()) {
			if (this.random.nextInt(4) == 0) {
				this.level().addParticle(ParticleTypes.WARPED_SPORE, this.getRandomX(0.6), this.getRandomY() + 0.3, this.getRandomZ(0.6), 0.0, 0.02, 0.0);
			}
		} else if (this.isAlive() && this.tickCount % 40 == 0 && this.getHealth() < this.getMaxHealth()) {
			this.heal(1.0F);
		}
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
		if (!this.level().isClientSide()) {
			AreaEffectCloud cloud = new AreaEffectCloud(this.level(), this.getX(), this.getY(), this.getZ());
			cloud.setRadius(3.5F);
			cloud.setRadiusOnUse(-0.3F);
			cloud.setWaitTime(5);
			cloud.setDuration(160);
			cloud.setRadiusPerTick(-cloud.getRadius() / cloud.getDuration());
			cloud.setParticle(ParticleTypes.WARPED_SPORE);
			cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 0));
			cloud.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160, 0));
			this.level().addFreshEntity(cloud);
		}
	}

	@Override
	protected void onHit(LivingEntity target) {
		super.onHit(target);
		this.afflict(target, MobEffects.POISON, 80, 0);
	}

	@Override
	protected float pitchFactor() {
		return 0.8F;
	}

	@Override
	protected int experience() {
		return 15;
	}
}
