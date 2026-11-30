package com.ceniza.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Mutación del Chillón: "Banshee". Melena blanca, garganta que brilla y una mandíbula que le
 * llega a la cintura. Su chillido llega más lejos, se repite más a menudo y además
 * hace daño, marea y te congela. Mutación de hielo: vive en los biomas nevados.
 */
public class BansheeZombie extends ScreamerZombie {
	public BansheeZombie(EntityType<? extends Zombie> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createMutantAttributes() {
		return Zombie.createAttributes()
			.add(Attributes.MAX_HEALTH, 44.0)
			.add(Attributes.MOVEMENT_SPEED, 0.25)
			.add(Attributes.ATTACK_DAMAGE, 4.0)
			.add(Attributes.FOLLOW_RANGE, 56.0);
	}

	@Override
	protected double screamRadius() {
		return 28.0;
	}

	@Override
	protected int screamCooldown() {
		return 160 + this.random.nextInt(80);
	}

	@Override
	protected void onScreamed(Player player) {
		if (player.distanceToSqr(this) < 14 * 14) {
			player.hurt(this.damageSources().sonicBoom(this), 4.0F);
		}
		player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, this.scaled(140), 0), this);
		// mutación de hielo: el chillido te congela (escarcha en pantalla, daño por frío y lentitud)
		if (player.canFreeze()) {
			player.setTicksFrozen(Math.max(player.getTicksFrozen(), player.getTicksRequiredToFreeze() + this.scaled(160)));
		}
	}

	@Override
	protected void onHit(LivingEntity target) {
		super.onHit(target);
		if (target.canFreeze()) {
			target.setTicksFrozen(Math.max(target.getTicksFrozen(), target.getTicksRequiredToFreeze() + 60));
		}
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level().isClientSide() && this.random.nextInt(3) == 0) {
			this.level().addParticle(ParticleTypes.SNOWFLAKE, this.getRandomX(0.6), this.getRandomY(), this.getRandomZ(0.6), 0.0, -0.02, 0.0);
		}
	}

	@Override
	protected float pitchFactor() {
		return 0.85F;
	}

	@Override
	protected int experience() {
		return 34;
	}
}
