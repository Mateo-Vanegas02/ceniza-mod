package com.ceniza.entity;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/**
 * Mutación del Reptante: "Ciempiés". Le brotaron dos pares más de brazos y una cola de vértebras.
 * Corre por el suelo y por las paredes; te agarra y te envenena.
 */
public class CentipedeZombie extends CrawlerZombie {
	public CentipedeZombie(EntityType<? extends Zombie> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createMutantAttributes() {
		return Zombie.createAttributes()
			.add(Attributes.MAX_HEALTH, 28.0)
			.add(Attributes.MOVEMENT_SPEED, 0.31)
			.add(Attributes.ATTACK_DAMAGE, 4.0)
			.add(Attributes.ARMOR, 4.0)
			.add(Attributes.SAFE_FALL_DISTANCE, 8.0);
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
		super.onHit(target);
		this.afflict(target, MobEffects.POISON, 80, 0);
	}

	@Override
	protected float pitchFactor() {
		return 0.8F;
	}

	@Override
	protected int experience() {
		return 14;
	}
}
