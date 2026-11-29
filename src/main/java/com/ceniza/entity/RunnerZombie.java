package com.ceniza.entity;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/** Corredor: flaco, de brazos largos y encorvado. Muy rápido pero frágil. Sus zarpazos debilitan. */
public class RunnerZombie extends DivisionZombie {
	public RunnerZombie(EntityType<? extends Zombie> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Zombie.createAttributes()
			.add(Attributes.MAX_HEALTH, 18.0)
			.add(Attributes.MOVEMENT_SPEED, 0.36)
			.add(Attributes.ATTACK_DAMAGE, 3.0)
			.add(Attributes.FOLLOW_RANGE, 48.0);
	}

	@Override
	protected void onHit(LivingEntity target) {
		this.afflict(target, MobEffects.WEAKNESS, 120, 0);
	}

	@Override
	protected ZombieSounds.Voice voice() {
		return ZombieSounds.RUNNER;
	}

	@Override
	protected int experience() {
		return 7;
	}
}
