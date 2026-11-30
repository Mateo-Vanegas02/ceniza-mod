package com.ceniza.skill;

import com.ceniza.Ceniza;
import com.ceniza.entity.DivisionZombie;
import com.ceniza.entity.ModEffects;
import com.ceniza.entity.MutationGate;
import com.ceniza.gun.PlayerGunModifiers;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Lo que hacen los nodos: atributos, modificadores de armas y efectos periódicos. */
public final class SkillEffects {
	private static final ResourceLocation MOD_ADD = Ceniza.id("skill_add");
	private static final ResourceLocation MOD_MUL = Ceniza.id("skill_mul");
	private static final Map<UUID, Long> ADRENALINE_READY = new HashMap<>();

	private SkillEffects() {
	}

	public static void register() {
		PlayerGunModifiers.register(new GunMods());
		ServerTickEvents.END_SERVER_TICK.register(SkillEffects::tick);
	}

	// ------------------------------------------------------------------ armas (servidor y cliente)

	private static final class GunMods implements PlayerGunModifiers {
		@Override
		public float recoilMult(Player p) {
			SkillData d = SkillSystem.get(p);
			return f(d, SkillNode.B_STEADY, 0.85F) * f(d, SkillNode.B_ASSAULT, 0.70F);
		}

		@Override
		public float reloadTimeMult(Player p) {
			SkillData d = SkillSystem.get(p);
			return f(d, SkillNode.B_RELOAD, 0.85F) * f(d, SkillNode.B_ASSAULT, 0.65F);
		}

		@Override
		public float spreadMult(Player p) {
			SkillData d = SkillSystem.get(p);
			return f(d, SkillNode.B_TUNING, 0.85F) * f(d, SkillNode.B_MARKSMAN, 0.75F);
		}

		@Override
		public float wearMult(Player p) {
			SkillData d = SkillSystem.get(p);
			return f(d, SkillNode.B_CARE, 0.75F) * f(d, SkillNode.E_MAINT, 0.85F) * f(d, SkillNode.B_ARMORER, 0.30F);
		}

		@Override
		public float jamChanceMult(Player p) {
			SkillData d = SkillSystem.get(p);
			return f(d, SkillNode.B_FIELD, 0.40F) * f(d, SkillNode.B_ARMORER, 0.0F);
		}

		@Override
		public float aimSwayMult(Player p) {
			SkillData d = SkillSystem.get(p);
			return f(d, SkillNode.B_BREATH, 0.60F) * f(d, SkillNode.B_MARKSMAN, 0.60F);
		}

		@Override
		public boolean canCraft(Player p, ResourceLocation recipe) {
			return RecipeGates.canCraft(p, recipe);
		}

		@Override
		public float craftQualityBonus(Player p) {
			SkillData d = SkillSystem.get(p);
			float b = 0;
			if (d.has(SkillNode.B_HANDLOAD)) b += 0.20F;
			if (d.has(SkillNode.E_LATHE)) b += 0.15F;
			if (d.has(SkillNode.B_ARMORER)) b += 0.40F;
			if (d.has(SkillNode.X_GRENADIER)) b += 0.30F;
			return b;
		}

		private static float f(SkillData d, SkillNode n, float v) {
			return d.has(n) ? v : 1.0F;
		}
	}

	// ------------------------------------------------------------------ atributos

	/** Vuelve a calcular los atributos del jugador según sus nodos. */
	public static void refresh(ServerPlayer player) {
		SkillData d = SkillSystem.get(player);
		Map<Holder<Attribute>, Double> add = new LinkedHashMap<>();
		Map<Holder<Attribute>, Double> mul = new LinkedHashMap<>();
		// Ingeniería
		if (d.has(SkillNode.E_BUILDER)) add.merge(Attributes.BLOCK_INTERACTION_RANGE, 1.0, Double::sum);
		if (d.has(SkillNode.E_TOOLS)) mul.merge(Attributes.BLOCK_BREAK_SPEED, 0.20, Double::sum);
		if (d.has(SkillNode.E_PLATING)) add.merge(Attributes.ARMOR, 2.0, Double::sum);
		if (d.has(SkillNode.E_SCAFFOLD)) {
			add.merge(Attributes.BLOCK_INTERACTION_RANGE, 1.0, Double::sum);
			add.merge(Attributes.SAFE_FALL_DISTANCE, 3.0, Double::sum);
		}
		if (d.has(SkillNode.E_MECHANIC)) mul.merge(Attributes.BLOCK_BREAK_SPEED, 0.40, Double::sum);
		if (d.has(SkillNode.E_FORTIFIER)) {
			add.merge(Attributes.ARMOR, 4.0, Double::sum);
			add.merge(Attributes.ARMOR_TOUGHNESS, 2.0, Double::sum);
			add.merge(Attributes.KNOCKBACK_RESISTANCE, 0.3, Double::sum);
		}
		if (d.has(SkillNode.E_ELECTRICIAN)) add.merge(Attributes.BLOCK_INTERACTION_RANGE, 2.0, Double::sum);
		// Explosivos
		if (d.has(SkillNode.X_DRILL)) mul.merge(Attributes.BLOCK_BREAK_SPEED, 0.15, Double::sum);
		if (d.has(SkillNode.X_BLASTPROOF)) add.merge(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, 0.8, Double::sum);
		// Medicina
		if (d.has(SkillNode.M_CONSTITUTION)) add.merge(Attributes.MAX_HEALTH, 2.0, Double::sum);
		if (d.has(SkillNode.M_TOUGH)) add.merge(Attributes.MAX_HEALTH, 4.0, Double::sum);
		if (d.has(SkillNode.M_SURGEON)) add.merge(Attributes.MAX_HEALTH, 6.0, Double::sum);
		// Supervivencia
		if (d.has(SkillNode.S_STRIKE)) add.merge(Attributes.ATTACK_DAMAGE, 1.0, Double::sum);
		if (d.has(SkillNode.S_SCAVENGER)) add.merge(Attributes.LUCK, 1.0, Double::sum);
		if (d.has(SkillNode.S_ENDURANCE)) {
			mul.merge(Attributes.MOVEMENT_SPEED, 0.05, Double::sum);
			add.merge(Attributes.MAX_HEALTH, 2.0, Double::sum);
		}
		if (d.has(SkillNode.S_BERSERKER)) {
			add.merge(Attributes.ATTACK_DAMAGE, 3.0, Double::sum);
			mul.merge(Attributes.ATTACK_SPEED, 0.15, Double::sum);
		}
		if (d.has(SkillNode.S_SCOUT)) {
			mul.merge(Attributes.MOVEMENT_SPEED, 0.10, Double::sum);
			add.merge(Attributes.LUCK, 2.0, Double::sum);
		}

		List<Holder<Attribute>> all = List.of(Attributes.MAX_HEALTH, Attributes.ARMOR, Attributes.ARMOR_TOUGHNESS, Attributes.KNOCKBACK_RESISTANCE,
			Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, Attributes.MOVEMENT_SPEED, Attributes.ATTACK_DAMAGE, Attributes.ATTACK_SPEED, Attributes.LUCK,
			Attributes.BLOCK_INTERACTION_RANGE, Attributes.SAFE_FALL_DISTANCE, Attributes.BLOCK_BREAK_SPEED);
		for (Holder<Attribute> attr : all) {
			AttributeInstance inst = player.getAttribute(attr);
			if (inst == null) continue;
			inst.removeModifier(MOD_ADD);
			inst.removeModifier(MOD_MUL);
			Double a = add.get(attr);
			if (a != null) inst.addTransientModifier(new AttributeModifier(MOD_ADD, a, AttributeModifier.Operation.ADD_VALUE));
			Double m = mul.get(attr);
			if (m != null) inst.addTransientModifier(new AttributeModifier(MOD_MUL, m, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
		}
		if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
	}

	// ------------------------------------------------------------------ efectos periódicos

	private static void tick(MinecraftServer server) {
		int t = server.getTickCount();
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			if (!p.isAlive() || p.isSpectator()) continue;
			SkillData d = SkillSystem.get(p);
			if (d.nodes.isEmpty()) continue;
			// cada medio segundo: sigilo, adrenalina
			if ((t + p.getId()) % 10 == 0) {
				stealth(p, d);
				adrenaline(p, d, server);
			}
			if ((t + p.getId()) % 20 != 0) continue;
			// cada segundo
			if (d.has(SkillNode.E_ELECTRICIAN) || d.has(SkillNode.S_SCOUT)) {
				MobEffectInstance nv = p.getEffect(MobEffects.NIGHT_VISION);
				if (nv == null || nv.getDuration() < 260) {
					p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, true, false, true));
				}
			}
			if (d.has(SkillNode.G_TOXIN)) {
				p.removeEffect(MobEffects.POISON);
				p.removeEffect(MobEffects.CONFUSION);
				p.removeEffect(MobEffects.HUNGER);
			}
			bleeding(p, d);
			int sec = t / 20;
			if (d.has(SkillNode.M_RECOVERY) && sec % 12 == 0 && p.getFoodData().getFoodLevel() >= 14 && p.getHealth() < p.getMaxHealth()) {
				p.heal(1.0F);
			}
			if (d.has(SkillNode.M_AURA) && sec % 10 == 0) {
				aura(p, d);
			}
			int repairEvery = 20;
			if (d.has(SkillNode.E_REPAIR) && sec % repairEvery == 0) {
				repair(p, d.has(SkillNode.E_MECHANIC) ? 6 : 2);
			}
			if (d.has(SkillNode.S_TRACKING) && p.isCrouching()) {
				glowAround(p, 24.0, false);
			}
			if (d.has(SkillNode.G_HUNTER)) {
				glowAround(p, 16.0, true);
			}
		}
	}

	private static void bleeding(ServerPlayer p, SkillData d) {
		MobEffectInstance b = p.getEffect(ModEffects.BLEEDING);
		if (b == null) return;
		if (d.has(SkillNode.M_SURGEON)) {
			p.removeEffect(ModEffects.BLEEDING);
			return;
		}
		int extra = 0;
		if (d.has(SkillNode.M_FIRSTAID)) extra += 20; // el doble de rápido = la mitad de duración
		if (d.has(SkillNode.G_ANTIBODY)) extra += 10;
		if (extra == 0) return;
		int left = b.getDuration() - extra;
		Holder<MobEffect> effect = ModEffects.BLEEDING;
		int amp = b.getAmplifier();
		p.removeEffect(effect);
		if (left > 0) p.addEffect(new MobEffectInstance(effect, left, amp, b.isAmbient(), b.isVisible(), b.showIcon()));
	}

	private static void aura(ServerPlayer p, SkillData d) {
		boolean para = d.has(SkillNode.M_PARAMEDIC);
		double r = para ? 16.0 : 8.0;
		float amount = para ? 2.0F : 1.0F;
		for (ServerPlayer ally : p.serverLevel().getEntitiesOfClass(ServerPlayer.class, p.getBoundingBox().inflate(r), e -> e.isAlive() && !e.isSpectator())) {
			if (ally.getHealth() < ally.getMaxHealth()) {
				float before = ally.getHealth();
				ally.heal(amount);
				if (ally != p) SkillXp.medicine(p, ally.getHealth() - before, true);
			}
			if (para && ally != p) {
				ally.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 220, 0, true, false, true));
			}
		}
		if (para) p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 220, 0, true, false, true));
	}

	private static void adrenaline(ServerPlayer p, SkillData d, MinecraftServer server) {
		if (!d.has(SkillNode.M_ADRENALINE) || p.getHealth() > p.getMaxHealth() * 0.3F) return;
		long now = server.overworld().getGameTime();
		Long ready = ADRENALINE_READY.get(p.getUUID());
		if (ready != null && now < ready) return;
		ADRENALINE_READY.put(p.getUUID(), now + 90 * 20);
		p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 1));
		p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 1));
		p.level().playSound(null, p.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.0F, 1.4F);
		p.displayClientMessage(net.minecraft.network.chat.Component.literal("¡Adrenalina!").withStyle(net.minecraft.ChatFormatting.RED), true);
	}

	private static void repair(ServerPlayer p, int amount) {
		for (EquipmentSlot slot : EquipmentSlot.values()) {
			ItemStack s = p.getItemBySlot(slot);
			if (!s.isEmpty() && s.isDamageableItem() && s.isDamaged()) {
				s.setDamageValue(Math.max(0, s.getDamageValue() - amount));
			}
		}
	}

	/** Sigilo: agachado, los zombis que te persiguen desde lejos te pierden; en la oscuridad, Sombra te vuelve invisible. */
	private static void stealth(ServerPlayer p, SkillData d) {
		if (!p.isCrouching()) return;
		double lose = Double.MAX_VALUE;
		if (d.has(SkillNode.S_SOFTSTEP)) lose = 10.0;
		if (d.has(SkillNode.S_HIDE)) lose = 5.0;
		boolean bio = d.has(SkillNode.G_BIOENGINEER);
		if (lose < Double.MAX_VALUE || bio) {
			for (Mob mob : p.serverLevel().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(40.0), m -> m.getTarget() == p && m instanceof Zombie)) {
				double dist = mob.distanceTo(p);
				boolean mutation = MutationGate.rules().containsKey(mob.getType());
				double limit = lose;
				if (bio && !mutation) limit = Math.min(limit, 2.5);
				if (dist > limit) {
					mob.setTarget(null);
					mob.getNavigation().stop();
				}
			}
		}
		if (d.has(SkillNode.S_SHADOW)) {
			ServerLevel level = p.serverLevel();
			BlockPos pos = p.blockPosition();
			if (level.getMaxLocalRawBrightness(pos) <= 7) {
				p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 30, 0, true, false, true));
			}
		}
	}

	private static void glowAround(ServerPlayer p, double r, boolean onlyMutations) {
		AABB box = p.getBoundingBox().inflate(r);
		for (LivingEntity e : p.serverLevel().getEntitiesOfClass(LivingEntity.class, box, e -> e instanceof DivisionZombie || e instanceof Zombie)) {
			if (onlyMutations && !MutationGate.rules().containsKey(e.getType())) continue;
			e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 30, 0, true, false, false));
		}
	}

	public static boolean isMutation(LivingEntity e) {
		return MutationGate.rules().containsKey(e.getType());
	}
}
