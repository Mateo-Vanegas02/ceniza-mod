package com.ceniza.entity;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/** Bruto: mole enorme con brazos de gorila. Lento, aguanta muchísimo y te lanza aturdido por los aires. */
public class BruteZombie extends DivisionZombie {
	public BruteZombie(EntityType<? extends Zombie> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Zombie.createAttributes()
			.add(Attributes.MAX_HEALTH, 90.0)
			.add(Attributes.MOVEMENT_SPEED, 0.21)
			.add(Attributes.ATTACK_DAMAGE, 10.0)
			.add(Attributes.ATTACK_KNOCKBACK, 1.5)
			.add(Attributes.ARMOR, 8.0)
			.add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
			.add(Attributes.STEP_HEIGHT, 1.0)
			.add(Attributes.FOLLOW_RANGE, 40.0);
	}

	@Override
	protected void onHit(LivingEntity target) {
		target.setDeltaMovement(target.getDeltaMovement().add(0.0, 0.45, 0.0));
		target.hurtMarked = true;
		this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
			SoundEvents.IRON_GOLEM_ATTACK, this.getSoundSource(), 1.0F, 0.7F);
		this.afflict(target, MobEffects.CONFUSION, 120, 0);
		this.afflict(target, MobEffects.MOVEMENT_SLOWDOWN, 40, 2);
	}

	@Override
	protected ZombieSounds.Voice voice() {
		return ZombieSounds.BRUTE;
	}

	@Override
	protected int experience() {
		return 35;
	}
}
