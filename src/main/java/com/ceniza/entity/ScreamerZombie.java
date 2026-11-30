package com.ceniza.entity;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Mutación "Chillón": la boca se le abrió hasta el pecho. Cuando te ve, chilla:
 * te envuelve en oscuridad, te paraliza un instante y enfurece a todos los monstruos
 * de alrededor (velocidad + fuerza), que van a por ti.
 */
public class ScreamerZombie extends DivisionZombie {
	private static final byte SCREAM_EVENT = 99;
	public static final int SCREAM_TICKS = 30;
	private int cooldown = 60;
	/** Solo cliente: ticks que quedan de la animación de chillido. */
	public int screamAnim;

	public ScreamerZombie(EntityType<? extends Zombie> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Zombie.createAttributes()
			.add(Attributes.MAX_HEALTH, 30.0)
			.add(Attributes.MOVEMENT_SPEED, 0.24)
			.add(Attributes.ATTACK_DAMAGE, 3.0)
			.add(Attributes.FOLLOW_RANGE, 48.0);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level().isClientSide()) {
			if (this.screamAnim > 0) {
				this.screamAnim--;
			}
			return;
		}
		if (this.cooldown > 0) {
			this.cooldown--;
			return;
		}
		LivingEntity target = this.getTarget();
		if (target != null && target.isAlive() && this.distanceToSqr(target) < (this.screamRadius() + 4) * (this.screamRadius() + 4) && this.hasLineOfSight(target)) {
			this.scream(target);
		}
	}

	/** Alcance del chillido sobre jugadores (bloques). */
	protected double screamRadius() {
		return 20.0;
	}

	protected int screamCooldown() {
		return 240 + this.random.nextInt(100);
	}

	/** Efecto extra del chillido en cada jugador alcanzado. */
	protected void onScreamed(Player player) {
	}

	private void scream(LivingEntity target) {
		this.cooldown = this.screamCooldown();
		this.playSound(ZombieSounds.SCREAMER_SCREAM, 4.0F, 0.9F + this.random.nextFloat() * 0.15F);
		this.level().broadcastEntityEvent(this, SCREAM_EVENT);
		for (Player player : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(this.screamRadius()))) {
			if (player.isCreative() || player.isSpectator()) {
				continue;
			}
			player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, this.scaled(160), 0), this);
			if (player.distanceToSqr(this) < 10 * 10) {
				player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 3), this);
			}
			this.onScreamed(player);
		}
		for (Monster monster : this.level().getEntitiesOfClass(Monster.class, this.getBoundingBox().inflate(28.0), m -> m != this && m.isAlive())) {
			monster.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 0), this);
			monster.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 0), this);
			if (monster.getTarget() == null) {
				monster.setTarget(target);
			}
		}
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id == SCREAM_EVENT) {
			this.screamAnim = SCREAM_TICKS;
		} else {
			super.handleEntityEvent(id);
		}
	}

	@Override
	protected void onHit(LivingEntity target) {
		this.afflict(target, MobEffects.BLINDNESS, 60, 0);
	}

	@Override
	protected ZombieSounds.Voice voice() {
		return ZombieSounds.SCREAMER;
	}

	@Override
	protected int experience() {
		return 16;
	}
}
