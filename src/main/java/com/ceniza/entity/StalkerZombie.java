package com.ceniza.entity;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.ZombieAttackGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/**
 * Mutación "Acechador": anda a cuatro patas con la columna rota hacia arriba, trepa paredes,
 * salta sobre ti y te desgarra (sangrado que se acumula con cada zarpazo).
 */
public class StalkerZombie extends DivisionZombie {
	public StalkerZombie(EntityType<? extends Zombie> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Zombie.createAttributes()
			.add(Attributes.MAX_HEALTH, 34.0)
			.add(Attributes.MOVEMENT_SPEED, 0.32)
			.add(Attributes.ATTACK_DAMAGE, 5.0)
			.add(Attributes.ARMOR, 2.0)
			.add(Attributes.FOLLOW_RANGE, 48.0)
			.add(Attributes.SAFE_FALL_DISTANCE, 8.0);
	}

	@Override
	protected void addBehaviourGoals() {
		this.goalSelector.addGoal(2, new LeapAtTargetGoal(this, 0.5F));
		this.goalSelector.addGoal(3, new ZombieAttackGoal(this, 1.15, false));
		this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.9));
		this.addHuntTargets();
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		return new WallClimberNavigation(this, level);
	}

	@Override
	public boolean onClimbable() {
		return this.horizontalCollision || super.onClimbable();
	}

	@Override
	protected void onHit(LivingEntity target) {
		MobEffectInstance current = target.getEffect(ModEffects.BLEEDING);
		int level = current == null ? 0 : Math.min(current.getAmplifier() + 1, 2);
		this.afflict(target, ModEffects.BLEEDING, 160, level);
	}

	@Override
	protected ZombieSounds.Voice voice() {
		return ZombieSounds.STALKER;
	}

	@Override
	protected int experience() {
		return 18;
	}
}
