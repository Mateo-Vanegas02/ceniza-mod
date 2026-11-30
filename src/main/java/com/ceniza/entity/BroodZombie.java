package com.ceniza.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/**
 * Mutación del Hinchado: "Incubadora". La barriga está llena de huevos que brillan.
 * Al reventar o morir, además de la nube de esporas, suelta una camada de reptantes.
 */
public class BroodZombie extends BloaterZombie {
	public BroodZombie(EntityType<? extends Zombie> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createMutantAttributes() {
		return Zombie.createAttributes()
			.add(Attributes.MAX_HEALTH, 56.0)
			.add(Attributes.MOVEMENT_SPEED, 0.2)
			.add(Attributes.ATTACK_DAMAGE, 3.0)
			.add(Attributes.ARMOR, 2.0);
	}

	@Override
	protected void release() {
		super.release();
		LivingEntity target = this.getTarget();
		int brood = 2 + this.random.nextInt(2);
		for (int i = 0; i < brood; i++) {
			CrawlerZombie crawler = ModEntities.CRAWLER.create(this.level());
			if (crawler == null) {
				continue;
			}
			crawler.moveTo(this.getX() + (this.random.nextDouble() - 0.5) * 1.6, this.getY(), this.getZ() + (this.random.nextDouble() - 0.5) * 1.6,
				this.random.nextFloat() * 360.0F, 0.0F);
			if (target != null) {
				crawler.setTarget(target);
			}
			this.level().addFreshEntity(crawler);
		}
	}

	@Override
	protected float pitchFactor() {
		return 0.75F;
	}

	@Override
	protected int experience() {
		return 26;
	}
}
