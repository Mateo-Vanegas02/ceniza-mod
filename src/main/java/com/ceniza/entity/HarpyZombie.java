package com.ceniza.entity;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * Mutación del Alado: "Arpía". Cuatro alas, cresta de hueso y garras en los pies.
 * Te sube más alto que el Alado y sus garras te dejan sangrando.
 */
public class HarpyZombie extends WingedZombie {
	public HarpyZombie(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.xpReward = 24;
	}

	public static AttributeSupplier.Builder createMutantAttributes() {
		return Monster.createMonsterAttributes()
			.add(Attributes.MAX_HEALTH, 34.0)
			.add(Attributes.FLYING_SPEED, 0.75)
			.add(Attributes.MOVEMENT_SPEED, 0.36)
			.add(Attributes.ATTACK_DAMAGE, 6.0)
			.add(Attributes.ARMOR, 2.0)
			.add(Attributes.FOLLOW_RANGE, 48.0);
	}

	@Override
	public boolean doHurtTarget(Entity target) {
		boolean hit = super.doHurtTarget(target);
		if (hit && target instanceof LivingEntity living && !this.level().isClientSide()) {
			living.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 60, 3), this);
			MobEffectInstance current = living.getEffect(ModEffects.BLEEDING);
			int level = current == null ? 0 : Math.min(current.getAmplifier() + 1, 1);
			living.addEffect(new MobEffectInstance(ModEffects.BLEEDING, 120, level), this);
		}
		return hit;
	}

	@Override
	public float getVoicePitch() {
		return super.getVoicePitch() * 0.8F;
	}
}
