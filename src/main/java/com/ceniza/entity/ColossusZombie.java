package com.ceniza.entity;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Mutación del Bruto: "Coloso". Más grande todavía, acorazado con placas de hueso y con grietas
 * incandescentes por dentro. Además de sus golpes, cada pocos segundos golpea el suelo:
 * la onda lanza por los aires, quema y daña a todo lo que tenga cerca. Mutación de fuego:
 * vive en desiertos, badlands y el Nether, no le afecta la lava y sus golpes prenden fuego.
 */
public class ColossusZombie extends BruteZombie {
	private int slamCooldown = 60;

	public ColossusZombie(EntityType<? extends Zombie> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createMutantAttributes() {
		return Zombie.createAttributes()
			.add(Attributes.MAX_HEALTH, 180.0)
			.add(Attributes.MOVEMENT_SPEED, 0.2)
			.add(Attributes.ATTACK_DAMAGE, 16.0)
			.add(Attributes.ATTACK_KNOCKBACK, 2.0)
			.add(Attributes.ARMOR, 14.0)
			.add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
			.add(Attributes.STEP_HEIGHT, 1.5)
			.add(Attributes.FOLLOW_RANGE, 48.0);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level().isClientSide()) {
			if (this.random.nextInt(3) == 0) {
				this.level().addParticle(this.random.nextBoolean() ? ParticleTypes.LAVA : ParticleTypes.SMALL_FLAME,
					this.getRandomX(0.8), this.getRandomY(), this.getRandomZ(0.8), 0.0, 0.02, 0.0);
			}
			return;
		}
		if (!this.isAlive()) {
			return;
		}
		// es de fuego (no le afecta la lava), pero el sol lo sigue agrietando: también muere de día
		if (this.tickCount % 20 == 0 && this.isSunBurnTick()) {
			this.hurt(this.damageSources().onFire(), 4.0F);
		}
		if (this.slamCooldown > 0) {
			this.slamCooldown--;
			return;
		}
		LivingEntity target = this.getTarget();
		if (target != null && target.isAlive() && this.onGround() && this.distanceToSqr(target) < 5.5 * 5.5) {
			this.slam();
		}
	}

	@Override
	protected void onHit(LivingEntity target) {
		super.onHit(target);
		target.igniteForSeconds(5.0F);
	}

	private void slam() {
		this.slamCooldown = 100 + this.random.nextInt(60);
		this.swing(InteractionHand.MAIN_HAND);
		this.playSound(SoundEvents.RAVAGER_ROAR, 2.0F, 0.6F);
		this.playSound(SoundEvents.IRON_GOLEM_DAMAGE, 2.0F, 0.5F);
		if (this.level() instanceof ServerLevel server) {
			BlockState ground = this.getBlockStateOn();
			server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), this.getX(), this.getY() + 0.1, this.getZ(),
				120, 2.5, 0.1, 2.5, 0.2);
			server.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.3, this.getZ(), 3, 1.5, 0.1, 1.5, 0.0);
		}
		float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.5F;
		for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(6.0, 2.0, 6.0),
				e -> e != this && e.isAlive() && !(e instanceof Monster))) {
			if (victim.hurt(this.damageSources().mobAttack(this), damage)) {
				Vec3 away = victim.position().subtract(this.position()).multiply(1, 0, 1).normalize().scale(0.9);
				victim.setDeltaMovement(victim.getDeltaMovement().add(away.x, 0.7, away.z));
				victim.hurtMarked = true;
				this.afflict(victim, MobEffects.MOVEMENT_SLOWDOWN, 60, 2);
				victim.igniteForSeconds(3.0F);
			}
		}
	}

	@Override
	protected float pitchFactor() {
		return 0.65F;
	}

	@Override
	protected int experience() {
		return 80;
	}
}
