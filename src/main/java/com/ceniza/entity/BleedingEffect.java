package com.ceniza.entity;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/** Sangrado: pierdes medio corazón cada 1,5 s (más rápido en niveles altos), atraviesa la armadura. */
public class BleedingEffect extends MobEffect {
	public BleedingEffect() {
		super(MobEffectCategory.HARMFUL, 0x8A0B0B);
	}

	@Override
	public boolean applyEffectTick(LivingEntity entity, int amplifier) {
		entity.hurt(entity.damageSources().generic(), 1.0F);
		return true;
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
		int interval = Math.max(8, 30 >> amplifier);
		return duration % interval == 0;
	}
}
