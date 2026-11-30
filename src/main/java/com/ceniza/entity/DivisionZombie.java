package com.ceniza.entity;

import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Base de todas las divisiones de zombi con cuerpo propio.
 * <ul>
 *   <li>Nunca son bebés, no se ahogan en ahogados y no llevan armadura vanilla.</li>
 *   <li>Se queman con el sol (como el zombi normal): de día no sobrevive ninguno.</li>
 *   <li>No llaman refuerzos vanilla.</li>
 *   <li>Cada división deja un efecto distinto al golpear ({@link #onHit}) y da más
 *       experiencia cuanto más dura es ({@link #experience}).</li>
 * </ul>
 */
public abstract class DivisionZombie extends Zombie {
	protected DivisionZombie(EntityType<? extends Zombie> type, Level level) {
		super(type, level);
	}

	/** Voz propia de la división. */
	protected abstract ZombieSounds.Voice voice();

	/** Experiencia al morir. */
	protected abstract int experience();

	/** Efecto que deja el golpe cuerpo a cuerpo en la víctima (solo en el servidor). */
	protected void onHit(LivingEntity target) {
	}

	@Override
	public boolean doHurtTarget(Entity target) {
		boolean hit = super.doHurtTarget(target);
		if (hit && target instanceof LivingEntity living && !this.level().isClientSide()) {
			this.onHit(living);
		}
		return hit;
	}

	/** Duración ajustada a la dificultad: fácil x0.6, normal x1, difícil x1.5. */
	protected int scaled(int ticks) {
		return switch (this.level().getDifficulty()) {
			case PEACEFUL, EASY -> ticks * 3 / 5;
			case NORMAL -> ticks;
			case HARD -> ticks * 3 / 2;
		};
	}

	protected void afflict(LivingEntity target, Holder<MobEffect> effect, int ticks, int amplifier) {
		target.addEffect(new MobEffectInstance(effect, this.scaled(ticks), amplifier), this);
	}

	/** Objetivos de caza comunes: quien le pega, jugadores, aldeanos y gólems. */
	protected void addHuntTargets() {
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false));
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
	}

	/** Tono de voz: las mutaciones suenan más graves que su base. */
	protected float pitchFactor() {
		return 1.0F;
	}

	@Override
	public float getVoicePitch() {
		return super.getVoicePitch() * this.pitchFactor();
	}

	@Override
	protected int getBaseExperienceReward() {
		return this.experience();
	}

	@Override
	protected void randomizeReinforcementsChance() {
		AttributeInstance chance = this.getAttribute(Attributes.SPAWN_REINFORCEMENTS_CHANCE);
		if (chance != null) {
			chance.setBaseValue(0.0);
		}
	}

	@Override
	public void setBaby(boolean baby) {
		super.setBaby(false);
	}

	@Override
	protected boolean convertsInWater() {
		return false;
	}

	@Override
	protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return this.voice().ambient();
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return this.voice().hurt();
	}

	@Override
	protected SoundEvent getDeathSound() {
		return this.voice().death();
	}
}
