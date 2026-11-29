package com.ceniza.entity;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/** Reptante: medio cuerpo que se arrastra entre la hierba. Te agarra de los tobillos (lentitud fuerte). */
public class CrawlerZombie extends DivisionZombie {
	public CrawlerZombie(EntityType<? extends Zombie> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Zombie.createAttributes()
			.add(Attributes.MAX_HEALTH, 16.0)
			.add(Attributes.MOVEMENT_SPEED, 0.27)
			.add(Attributes.ATTACK_DAMAGE, 3.0);
	}

	@Override
	protected void onHit(LivingEntity target) {
		this.afflict(target, MobEffects.MOVEMENT_SLOWDOWN, 80, 2);
	}

	@Override
	protected ZombieSounds.Voice voice() {
		return ZombieSounds.CRAWLER;
	}

	@Override
	protected int experience() {
		return 5;
	}
}
