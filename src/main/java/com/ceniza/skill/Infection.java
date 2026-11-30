package com.ceniza.skill;

import com.ceniza.entity.DivisionZombie;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/**
 * Infección por mordedura: muy lenta (7 días de juego hasta el final) pero curable.
 * 0-25 %: incubación, sin síntomas. 25 %: hambre. 50 %: debilidad y mareos. 75 %: lentitud y fatiga.
 * 100 %: la fiebre te quita vida poco a poco. Se cura con antibióticos, manzana dorada encantada,
 * manzanas doradas (-20 % cada una; cura total para Farmacéutico), un Virólogo cerca o muriendo.
 */
public final class Infection {
	static final float BITE_CHANCE = 0.08F;

	private Infection() {
	}

	static void register() {
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
			if (blocked || damageTaken <= 0 || !(entity instanceof ServerPlayer player)) return;
			if (!(source.getDirectEntity() instanceof DivisionZombie)) return;
			if (!player.server.getGameRules().getBoolean(SkillSystem.INFECTION) || player.isCreative()) return;
			SkillData d = SkillSystem.get(player);
			if (d.infection > 0 || d.has(SkillNode.G_VIROLOGIST)) return;
			float chance = BITE_CHANCE;
			if (d.has(SkillNode.G_GLOVES)) chance *= 0.5F;
			if (player.getRandom().nextFloat() >= chance) return;
			d.infection = 1;
			SkillSystem.markDirty(player);
			player.sendSystemMessage(Component.literal("☣ Te han mordido. Sientes un escalofrío... Estás infectado/a.").withStyle(ChatFormatting.DARK_GREEN, ChatFormatting.BOLD)
				.append(Component.literal("\nAvanza muy despacio. Cúrate con antibióticos, una manzana dorada encantada o manzanas doradas.").withStyle(ChatFormatting.GRAY)));
			player.playNotifySound(SoundEvents.ZOMBIE_INFECT, SoundSource.PLAYERS, 0.8F, 0.8F);
		});
		ServerTickEvents.END_SERVER_TICK.register(Infection::tick);
	}

	public static float speed(SkillData d) {
		float s = 1.0F;
		if (d.has(SkillNode.G_ANTIBODY)) s *= 0.5F;
		if (d.has(SkillNode.M_IMMUNE)) s *= 0.7F;
		if (d.has(SkillNode.M_PHARMACIST)) s *= 0.3F;
		return s;
	}

	public static int stage(SkillData d) {
		if (d.infection <= 0) return 0;
		float p = d.infectionProgress();
		if (p >= 1.0F) return 4;
		if (p >= 0.75F) return 3;
		if (p >= 0.5F) return 2;
		if (p >= 0.25F) return 1;
		return 0;
	}

	private static void tick(MinecraftServer server) {
		if (server.getTickCount() % 20 != 0) return;
		boolean enabled = server.getGameRules().getBoolean(SkillSystem.INFECTION);
		int sec = server.getTickCount() / 20;
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			SkillData d = SkillSystem.get(p);
			if (d.has(SkillNode.G_VIROLOGIST) && sec % 5 == 0) virologist(p);
			if (d.infection <= 0 || !p.isAlive()) continue;
			if (!enabled || d.has(SkillNode.G_VIROLOGIST)) {
				cure(p, d, d.has(SkillNode.G_VIROLOGIST) ? "Tu propio sistema inmune de virólogo acaba con la infección." : null);
				continue;
			}
			int before = stage(d);
			d.infection = Math.min(SkillData.INFECTION_MAX, d.infection + Math.max(1, Math.round(20 * speed(d))));
			int now = stage(d);
			if (now != before) {
				announce(p, now);
				SkillSystem.markDirty(p);
			}
			if (sec % 30 == 0) SkillSystem.markDirty(p);
			symptoms(p, now, sec);
		}
	}

	private static void symptoms(ServerPlayer p, int stage, int sec) {
		if (stage >= 1) p.addEffect(new MobEffectInstance(MobEffects.HUNGER, 60, 0, true, false, true));
		if (stage >= 2) {
			p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, true, false, true));
			if (sec % 90 == 0) p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 140, 0, true, false, true));
		}
		if (stage >= 3) {
			p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, true, false, true));
			p.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 60, 0, true, false, true));
		}
		if (stage >= 4 && sec % 10 == 0) {
			p.hurt(p.damageSources().magic(), 1.0F);
		}
	}

	private static void announce(ServerPlayer p, int stage) {
		String text = switch (stage) {
			case 1 -> "☣ Tienes un hambre que no se calma. La infección avanza (25 %).";
			case 2 -> "☣ Te tiemblan las manos y te mareas. La infección avanza (50 %).";
			case 3 -> "☣ Te pesan las piernas, la vista se nubla. La infección avanza (75 %).";
			case 4 -> "☣ La fiebre te consume. Necesitas una cura YA.";
			default -> null;
		};
		if (text != null) {
			p.sendSystemMessage(Component.literal(text).withStyle(ChatFormatting.DARK_GREEN));
			p.playNotifySound(SoundEvents.ZOMBIE_VILLAGER_AMBIENT, SoundSource.PLAYERS, 0.6F, 0.7F);
		}
	}

	/** Golpe de cura de un Virólogo a los aliados cercanos (cada 5 s, un 2 % del total). */
	private static void virologist(ServerPlayer doctor) {
		for (ServerPlayer ally : doctor.serverLevel().getEntitiesOfClass(ServerPlayer.class, doctor.getBoundingBox().inflate(8.0), e -> e != doctor)) {
			SkillData d = SkillSystem.get(ally);
			if (d.infection <= 0) continue;
			d.infection -= SkillData.INFECTION_MAX / 50;
			SkillSystem.addXp(doctor, Branch.GENETICS, 3.0);
			SkillSystem.addXp(doctor, Branch.MEDICINE, 2.0);
			if (d.infection <= 0) {
				cure(ally, d, doctor.getScoreboardName() + " ha acabado con tu infección.");
				SkillSystem.addXp(doctor, Branch.MEDICINE, 40.0);
			} else {
				SkillSystem.markDirty(ally);
			}
		}
	}

	/** Llamado al detectar que el jugador ha comido o usado algo que cura. */
	static void onCureItem(ServerPlayer p, int goldenApples, int enchantedApples, int antibiotics) {
		SkillData d = SkillSystem.get(p);
		if (d.infection <= 0) return;
		if (enchantedApples > 0) {
			cure(p, d, "La manzana dorada encantada arrasa con la infección.");
		} else if (antibiotics > 0) {
			cure(p, d, "Los antibióticos hacen efecto: la infección remite.");
			SkillSystem.addXp(p, Branch.MEDICINE, 20.0);
		} else if (goldenApples > 0) {
			if (d.has(SkillNode.M_PHARMACIST)) {
				cure(p, d, "Como farmacéutico/a sabes sacar todo el partido a la manzana dorada: curado/a.");
			} else {
				d.infection -= goldenApples * SkillData.INFECTION_MAX / 5;
				if (d.infection <= 0) {
					cure(p, d, "La infección ha remitido del todo.");
				} else {
					p.sendSystemMessage(Component.literal("La manzana dorada frena la infección (-20 %). Ahora: "
						+ Math.round(d.infectionProgress() * 100) + " %.").withStyle(ChatFormatting.GREEN));
					SkillSystem.markDirty(p);
				}
			}
		}
	}

	public static void cure(ServerPlayer p, SkillData d, String message) {
		d.infection = 0;
		p.removeEffect(MobEffects.HUNGER);
		p.removeEffect(MobEffects.CONFUSION);
		SkillSystem.markDirty(p);
		if (message != null) {
			p.sendSystemMessage(Component.literal("✚ " + message).withStyle(ChatFormatting.GREEN));
			p.playNotifySound(SoundEvents.ZOMBIE_VILLAGER_CURE, SoundSource.PLAYERS, 0.6F, 1.2F);
		}
	}
}
