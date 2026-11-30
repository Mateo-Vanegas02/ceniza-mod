package com.ceniza.entity;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/**
 * Mutación del Corredor: "Desollado". Sin piel, todo músculo y hueso al aire.
 * Aún más rápido, salta sobre ti y sus zarpazos debilitan y hacen sangrar.
 */
public class FlayedZombie extends RunnerZombie {
	public FlayedZombie(EntityType<? extends Zombie> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createMutantAttributes() {
		return Zombie.createAttributes()
			.add(Attributes.MAX_HEALTH, 26.0)
			.add(Attributes.MOVEMENT_SPEED, 0.40)
			.add(Attributes.ATTACK_DAMAGE, 5.0)
			.add(Attributes.FOLLOW_RANGE, 56.0);
	}

	@Override
	protected void addBehaviourGoals() {
		super.addBehaviourGoals();
		this.goalSelector.addGoal(1, new LeapAtTargetGoal(this, 0.4F));
	}

	@Override
	protected void onHit(LivingEntity target) {
		super.onHit(target);
		MobEffectInstance current = target.getEffect(ModEffects.BLEEDING);
		int level = current == null ? 0 : Math.min(current.getAmplifier() + 1, 1);
		this.afflict(target, ModEffects.BLEEDING, 120, level);
	}

	@Override
	protected float pitchFactor() {
		return 0.8F;
	}

	@Override
	protected int experience() {
		return 16;
	}
}
