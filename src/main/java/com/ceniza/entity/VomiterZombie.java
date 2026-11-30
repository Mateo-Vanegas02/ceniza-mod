package com.ceniza.entity;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/**
 * Mutación del Escupidor: "Vomitador". Buches de bilis por todo el cuerpo y venas que brillan.
 * En vez de un escupitajo lanza una ráfaga de tres en abanico.
 */
public class VomiterZombie extends SpitterZombie {
	public VomiterZombie(EntityType<? extends Zombie> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createMutantAttributes() {
		return Zombie.createAttributes()
			.add(Attributes.MAX_HEALTH, 38.0)
			.add(Attributes.MOVEMENT_SPEED, 0.24)
			.add(Attributes.ATTACK_DAMAGE, 4.0)
			.add(Attributes.ARMOR, 2.0)
			.add(Attributes.FOLLOW_RANGE, 44.0);
	}

	@Override
	public void performRangedAttack(LivingEntity target, float power) {
		double dx = target.getX() - this.getX();
		double dz = target.getZ() - this.getZ();
		for (int i = -1; i <= 1; i++) {
			AcidSpit spit = new AcidSpit(this.level(), this);
			double angle = Math.toRadians(11.0 * i);
			double rx = dx * Math.cos(angle) - dz * Math.sin(angle);
			double rz = dx * Math.sin(angle) + dz * Math.cos(angle);
			double dy = target.getY(0.4) - spit.getY();
			double flat = Math.sqrt(rx * rx + rz * rz);
			spit.shoot(rx, dy + flat * 0.18, rz, 1.1F, 4.0F);
			this.level().addFreshEntity(spit);
		}
		this.playSound(ZombieSounds.SPITTER_SPIT, 1.5F, 0.7F + this.random.nextFloat() * 0.15F);
	}

	@Override
	protected void onHit(LivingEntity target) {
		this.afflict(target, MobEffects.WITHER, 80, 1);
	}

	@Override
	protected float pitchFactor() {
		return 0.8F;
	}

	@Override
	protected int experience() {
		return 26;
	}
}
