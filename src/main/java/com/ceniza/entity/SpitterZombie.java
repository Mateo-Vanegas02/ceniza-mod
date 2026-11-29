package com.ceniza.entity;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/**
 * Mutación "Escupidor": cuello estirado y un buche hinchado de bilis.
 * Se queda a distancia y te escupe ácido (marchitamiento + hambre).
 */
public class SpitterZombie extends DivisionZombie implements RangedAttackMob {
	public SpitterZombie(EntityType<? extends Zombie> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Zombie.createAttributes()
			.add(Attributes.MAX_HEALTH, 24.0)
			.add(Attributes.MOVEMENT_SPEED, 0.24)
			.add(Attributes.ATTACK_DAMAGE, 3.0)
			.add(Attributes.FOLLOW_RANGE, 40.0);
	}

	@Override
	protected void addBehaviourGoals() {
		this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 35, 55, 14.0F));
		this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0));
		this.addHuntTargets();
	}

	@Override
	public void performRangedAttack(LivingEntity target, float power) {
		AcidSpit spit = new AcidSpit(this.level(), this);
		double dx = target.getX() - this.getX();
		double dy = target.getY(0.4) - spit.getY();
		double dz = target.getZ() - this.getZ();
		double flat = Math.sqrt(dx * dx + dz * dz);
		spit.shoot(dx, dy + flat * 0.18, dz, 1.15F, 5.0F);
		this.playSound(ZombieSounds.SPITTER_SPIT, 1.2F, 0.9F + this.random.nextFloat() * 0.2F);
		this.level().addFreshEntity(spit);
	}

	@Override
	protected void onHit(LivingEntity target) {
		this.afflict(target, MobEffects.WITHER, 60, 0);
	}

	@Override
	protected ZombieSounds.Voice voice() {
		return ZombieSounds.SPITTER;
	}

	@Override
	protected int experience() {
		return 12;
	}
}
