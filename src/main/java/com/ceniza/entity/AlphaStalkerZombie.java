package com.ceniza.entity;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/**
 * Mutación del Acechador: "Acechador alfa". Placas de hueso, guadañas en los brazos y cinco ojos.
 * Mientras te acecha de lejos se vuelve invisible: solo se le ven los ojos y las venas que brillan.
 * Se revela al acercarse, y sus desgarros acumulan más sangrado.
 */
public class AlphaStalkerZombie extends StalkerZombie {
	/** Ticks que sigue visible tras recibir un golpe. */
	private int revealed;

	public AlphaStalkerZombie(EntityType<? extends Zombie> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createMutantAttributes() {
		return Zombie.createAttributes()
			.add(Attributes.MAX_HEALTH, 52.0)
			.add(Attributes.MOVEMENT_SPEED, 0.34)
			.add(Attributes.ATTACK_DAMAGE, 7.0)
			.add(Attributes.ARMOR, 4.0)
			.add(Attributes.FOLLOW_RANGE, 56.0)
			.add(Attributes.SAFE_FALL_DISTANCE, 10.0);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level().isClientSide() || !this.isAlive() || this.tickCount % 10 != 0) {
			return;
		}
		if (this.revealed > 0) {
			this.revealed -= 10;
		}
		LivingEntity target = this.getTarget();
		boolean lurking = this.revealed <= 0 && (target == null || this.distanceToSqr(target) > 7 * 7);
		if (lurking) {
			this.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 40, 0, false, false));
		} else if (this.hasEffect(MobEffects.INVISIBILITY)) {
			this.removeEffect(MobEffects.INVISIBILITY);
		}
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		boolean hurt = super.hurt(source, amount);
		if (hurt && !this.level().isClientSide()) {
			this.revealed = 60;
			this.removeEffect(MobEffects.INVISIBILITY);
		}
		return hurt;
	}

	@Override
	protected void onHit(LivingEntity target) {
		MobEffectInstance current = target.getEffect(ModEffects.BLEEDING);
		int level = current == null ? 0 : Math.min(current.getAmplifier() + 1, 3);
		this.afflict(target, ModEffects.BLEEDING, 200, level);
	}

	@Override
	protected float pitchFactor() {
		return 0.75F;
	}

	@Override
	protected int experience() {
		return 40;
	}
}
