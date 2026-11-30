package com.ceniza.skill;

import com.ceniza.entity.DivisionZombie;
import com.ceniza.gun.GunEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/** Cómo cambian los nodos el daño que haces y el que recibes. Se llama al principio de LivingEntity.hurt. */
public final class SkillCombat {
	private static boolean reentrant;

	private SkillCombat() {
	}

	static void register() {
		// Tirador: el arma ya decidió el disparo a la cabeza; añadimos el +30 % después.
		GunEvents.HIT.register((player, gun, target, distance, headshot, damage, killed) -> {
			if (!headshot || killed || reentrant || !(target instanceof LivingEntity living) || !living.isAlive()) return;
			if (!SkillSystem.get(player).has(SkillNode.B_MARKSMAN)) return;
			float extra = damage * 0.30F;
			if (extra >= living.getHealth()) {
				reentrant = true;
				try {
					living.invulnerableTime = 0;
					living.hurt(player.damageSources().playerAttack(player), extra);
				} finally {
					reentrant = false;
				}
			} else {
				living.setHealth(living.getHealth() - extra);
			}
		});
	}

	/** @return el daño final, o un número negativo para anular el golpe. */
	public static float modifyDamage(LivingEntity victim, DamageSource source, float amount) {
		if (reentrant || amount <= 0.0F) return amount;
		boolean explosion = source.is(DamageTypeTags.IS_EXPLOSION);

		// ---- recibe un jugador
		if (victim instanceof ServerPlayer p) {
			SkillData d = SkillSystem.get(p);
			if (!d.nodes.isEmpty()) {
				if (explosion) {
					if (d.has(SkillNode.X_ARTIFICER)) return -1.0F;
					if (d.has(SkillNode.X_DEMOLISHER) && source.getEntity() == p) return -1.0F;
					float m = 1.0F;
					if (d.has(SkillNode.X_SAFE)) m = 0.65F;
					if (d.has(SkillNode.X_BLASTPROOF)) m = 0.40F;
					amount *= m;
				}
				if (d.has(SkillNode.X_ARTIFICER) && source.is(DamageTypeTags.IS_FIRE)) {
					p.clearFire();
					return -1.0F;
				}
			}
		}

		// ---- pega un jugador
		if (source.getEntity() instanceof ServerPlayer attacker && attacker != victim) {
			SkillData d = SkillSystem.get(attacker);
			if (d.nodes.isEmpty()) return amount;
			float m = 1.0F;
			boolean zombie = victim instanceof DivisionZombie;
			boolean mutation = SkillEffects.isMutation(victim);
			if (zombie && d.has(SkillNode.G_WEAKSPOT)) m += 0.15F;
			if (mutation && d.has(SkillNode.G_BIOENGINEER)) m += 0.15F;
			if (mutation && d.has(SkillNode.G_HUNTER)) m += 0.35F;
			if (explosion) {
				if (d.has(SkillNode.X_CHARGE)) m += 0.15F;
				if (d.has(SkillNode.X_SHAPED)) m += 0.30F;
				if (d.has(SkillNode.X_DEMOLISHER)) m += 0.60F;
				if (d.has(SkillNode.X_INCENDIARY)) victim.igniteForSeconds(5.0F);
				if (d.has(SkillNode.X_SHOCK)) {
					victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1), attacker);
					victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0), attacker);
				}
				if (d.has(SkillNode.X_GRENADIER)) {
					victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 3), attacker);
				}
			}
			boolean melee = source.is(DamageTypes.PLAYER_ATTACK) && source.getDirectEntity() == attacker;
			if (melee) {
				if (d.has(SkillNode.S_SILENT) && victim instanceof Mob mob && mob.getTarget() != attacker) m += 0.50F;
			}
			amount *= m;
			if (melee && d.has(SkillNode.S_BERSERKER)) {
				attacker.heal(Math.min(amount, victim.getHealth()) * 0.15F);
			}
		}
		return amount;
	}
}
