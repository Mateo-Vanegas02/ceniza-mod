package com.ceniza.skill;

import com.ceniza.entity.DivisionZombie;
import com.ceniza.entity.MutationGate;
import com.ceniza.gun.GunEvents;
import com.ceniza.gun.GunLogic;
import com.ceniza.gun.GunProjectile;
import com.ceniza.station.Station;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * De dónde sale la experiencia de cada rama. Todo se gana haciendo: disparar, fabricar, construir,
 * estudiar zombis, volar cosas, curar y sobrevivir. La regla cenizaMultiplicadorXp lo escala todo.
 */
public final class SkillXp {
	/** Valores de estadísticas vistos en la última pasada, para premiar solo lo nuevo. */
	private static final Map<UUID, Map<String, Integer>> LAST = new HashMap<>();
	private static final Map<UUID, Float> LAST_HEALTH = new HashMap<>();
	/** Fabricación reciente en mesas (rendimientos decrecientes para que no se pueda "farmear" en bucle). */
	private static final Map<UUID, float[]> RECENT_CRAFTS = new HashMap<>();
	/** Jugadores que estaban en el Mundo Superior al caer la noche. */
	private static final Set<UUID> NIGHT_WATCH = new HashSet<>();

	private SkillXp() {
	}

	static void register() {
		GunEvents.HIT.register(SkillXp::onGunHit);
		GunEvents.CRAFT.register(SkillXp::onStationCraft);
		ServerLivingEntityEvents.AFTER_DEATH.register(SkillXp::onDeath);
		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, be) -> {
			if (!(player instanceof ServerPlayer sp)) return;
			if (state.is(ConventionalBlockTags.ORES)) SkillSystem.addXp(sp, Branch.EXPLOSIVES, 2.0);
			else if (state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(BlockTags.BASE_STONE_NETHER)) SkillSystem.addXp(sp, Branch.EXPLOSIVES, 0.15);
		});
		ServerTickEvents.END_SERVER_TICK.register(SkillXp::tick);
		// Entorno postapocalíptico: saquear por primera vez y arrancar Corazones de Moho.
		com.ceniza.world.WorldEvents.LOOT_OPENED.register((player, pos, firstTime) -> {
			if (firstTime) SkillSystem.addXp(player, Branch.SURVIVAL, 12.0);
		});
		com.ceniza.world.WorldEvents.MOLD_CORE_DESTROYED.register((player, pos) -> {
			SkillSystem.addXp(player, Branch.GENETICS, 120.0);
			SkillSystem.addXp(player, Branch.EXPLOSIVES, 30.0);
			player.displayClientMessage(Component.literal("☣ Corazón de Moho destruido: muestras para tu investigación").withStyle(ChatFormatting.GREEN), true);
		});
	}

	// ------------------------------------------------------------------ armas

	private static void onGunHit(ServerPlayer player, com.ceniza.gun.GunType gun, Entity target, double distance, boolean headshot, float damage, boolean killed) {
		if (!(target instanceof LivingEntity living) || !(target instanceof Enemy)) return;
		boolean explosive = "grenade_launcher".equals(gun.id()) || "drum_grenade_launcher".equals(gun.id()) || "rocket_launcher".equals(gun.id());
		Branch branch = explosive ? Branch.EXPLOSIVES : Branch.BALLISTICS;
		double xp = 0.5 + (headshot ? 1.0 : 0.0);
		if (killed) {
			xp += 6.0 + (headshot ? 4.0 : 0.0) + Math.min(10.0, distance / 8.0);
			xp *= killMultiplier(player, living);
		}
		SkillSystem.addXp(player, branch, xp);
	}

	private static void onStationCraft(ServerPlayer player, Station station, ItemStack result) {
		ResourceLocation id = BuiltInRegistries.ITEM.getKey(result.getItem());
		float[] recent = RECENT_CRAFTS.computeIfAbsent(player.getUUID(), k -> new float[1]);
		double diminish = 1.0 / (1.0 + recent[0] / 12.0);
		recent[0] += 1.0F;
		String path = id.getPath();
		if (path.equals("grenade_40mm") || path.equals("rocket") || path.equals("fuel_canister")) {
			SkillSystem.addXp(player, Branch.EXPLOSIVES, 8.0 * diminish);
			return;
		}
		switch (station) {
			case LATHE -> SkillSystem.addXp(player, Branch.ENGINEERING, 4.0 * diminish);
			case GUNSMITH_BENCH -> {
				SkillSystem.addXp(player, Branch.BALLISTICS, 18.0 * diminish);
				SkillSystem.addXp(player, Branch.ENGINEERING, 6.0 * diminish);
			}
			case RELOADING_PRESS -> SkillSystem.addXp(player, Branch.BALLISTICS, 2.5 * diminish);
		}
	}

	// ------------------------------------------------------------------ muertes

	private static double killMultiplier(ServerPlayer player, LivingEntity victim) {
		MutationGate.Rule rule = MutationGate.rules().get(victim.getType());
		if (rule == null) return victim instanceof DivisionZombie ? 1.0 : 0.5;
		double m = 2.5 + 0.5 * rule.tier();
		if (SkillSystem.get(player).has(SkillNode.G_HUNTER)) m *= 2.0;
		return m;
	}

	private static void onDeath(LivingEntity victim, DamageSource source) {
		if (!(source.getEntity() instanceof ServerPlayer player) || !(victim instanceof Enemy)) return;
		SkillData data = SkillSystem.get(player);
		boolean ceniza = victim instanceof DivisionZombie;
		MutationGate.Rule rule = MutationGate.rules().get(victim.getType());
		double base = 5.0 + player.getRandom().nextInt(16);
		double mult = killMultiplier(player, victim);

		Entity direct = source.getDirectEntity();
		boolean gun = source.is(GunLogic.BULLET) || direct instanceof GunProjectile;
		if (source.is(DamageTypeTags.IS_EXPLOSION)) {
			// granadas, cohetes, TNT: siempre cuenta para Explosivos
			SkillSystem.addXp(player, Branch.EXPLOSIVES, base * mult);
		} else if (!gun) {
			if (direct == player) {
				SkillSystem.addXp(player, Branch.SURVIVAL, base * mult);
			} else if (direct instanceof Projectile) {
				// arcos y ballestas vanilla
				SkillSystem.addXp(player, Branch.BALLISTICS, base * mult * 0.8);
				SkillSystem.addXp(player, Branch.SURVIVAL, base * mult * 0.3);
			}
		}

		if (ceniza) {
			double genetics = base * 0.4 * (rule != null ? 2.0 + rule.tier() : 1.0);
			if (data.has(SkillNode.G_DISSECT)) genetics *= 1.5;
			if (data.has(SkillNode.G_HUNTER) && rule != null) genetics *= 2.0;
			SkillSystem.addXp(player, Branch.GENETICS, genetics);
			String species = BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType()).toString();
			if (data.bestiary.add(species)) {
				SkillSystem.addXp(player, Branch.GENETICS, rule != null ? 150.0 + 50.0 * rule.tier() : 80.0);
				player.sendSystemMessage(Component.literal("📖 Nueva especie en tu bestiario: ").withStyle(ChatFormatting.GREEN)
					.append(victim.getType().getDescription().copy().withStyle(ChatFormatting.GOLD))
					.append(Component.literal(" (" + data.bestiary.size() + " estudiadas)").withStyle(ChatFormatting.DARK_GRAY)));
				player.playNotifySound(SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 0.9F);
				SkillSystem.markDirty(player);
			}
		}
	}

	// ------------------------------------------------------------------ curar

	/** Vida curada: a uno mismo cuenta poco; a los aliados cuenta mucho más. */
	public static void medicine(ServerPlayer healer, float hp, boolean ally) {
		if (hp <= 0) return;
		SkillSystem.addXp(healer, Branch.MEDICINE, hp * (ally ? 1.5 : 0.25));
	}

	// ------------------------------------------------------------------ sondeo periódico

	private static void tick(MinecraftServer server) {
		int t = server.getTickCount();
		if (t % 20 == 0) {
			for (ServerPlayer p : server.getPlayerList().getPlayers()) {
				Float last = LAST_HEALTH.put(p.getUUID(), p.getHealth());
				if (last != null && p.isAlive() && p.getHealth() > last) medicine(p, p.getHealth() - last, false);
			}
			nightCheck(server);
		}
		if (t % 1200 == 0) {
			RECENT_CRAFTS.values().forEach(r -> r[0] *= 0.7F);
		}
		if (t % 100 != 0) return;
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			pollStats(p);
		}
		LAST.keySet().removeIf(id -> server.getPlayerList().getPlayer(id) == null);
		LAST_HEALTH.keySet().removeIf(id -> server.getPlayerList().getPlayer(id) == null);
	}

	private static void pollStats(ServerPlayer p) {
		var stats = p.getStats();
		Map<String, Integer> last = LAST.get(p.getUUID());
		boolean first = last == null;
		if (first) {
			last = new HashMap<>();
			LAST.put(p.getUUID(), last);
		}
		int crafted = 0, placed = 0;
		for (Item item : BuiltInRegistries.ITEM) {
			crafted += stats.getValue(Stats.ITEM_CRAFTED.get(item));
			if (item instanceof BlockItem) placed += stats.getValue(Stats.ITEM_USED.get(item));
		}
		int tnt = stats.getValue(Stats.ITEM_CRAFTED.get(Items.TNT));
		int sneak = stats.getValue(Stats.CUSTOM.get(Stats.CROUCH_ONE_CM));
		int chests = stats.getValue(Stats.CUSTOM.get(Stats.OPEN_CHEST)) + stats.getValue(Stats.CUSTOM.get(Stats.OPEN_BARREL));
		int gapple = stats.getValue(Stats.ITEM_USED.get(Items.GOLDEN_APPLE));
		int egapple = stats.getValue(Stats.ITEM_USED.get(Items.ENCHANTED_GOLDEN_APPLE));
		int potions = stats.getValue(Stats.ITEM_USED.get(Items.POTION)) + stats.getValue(Stats.ITEM_USED.get(Items.SPLASH_POTION));
		int medkit = 0;
		for (String id : new String[]{"bandage", "painkillers", "antibiotics", "medkit", "first_aid_kit"}) {
			Item it = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("ceniza", id));
			if (it != Items.AIR) medkit += stats.getValue(Stats.ITEM_USED.get(it));
		}

		int dCrafted = delta(last, "crafted", crafted, first);
		int dPlaced = delta(last, "placed", placed, first);
		int dTnt = delta(last, "tnt", tnt, first);
		int dSneak = delta(last, "sneak", sneak, first);
		int dChests = delta(last, "chests", chests, first);
		int dGapple = delta(last, "gapple", gapple, first);
		int dEgapple = delta(last, "egapple", egapple, first);
		int dPotions = delta(last, "potions", potions, first);
		int dMedkit = delta(last, "medkit", medkit, first);
		if (first) return;

		if (dCrafted > 0) SkillSystem.addXp(p, Branch.ENGINEERING, Math.min(40, dCrafted) * 0.5);
		if (dPlaced > 0) SkillSystem.addXp(p, Branch.ENGINEERING, Math.min(200, dPlaced) * 0.12);
		if (dTnt > 0) SkillSystem.addXp(p, Branch.EXPLOSIVES, dTnt * 10.0);
		if (dSneak > 0) SkillSystem.addXp(p, Branch.SURVIVAL, dSneak / 2000.0);
		if (dChests > 0) SkillSystem.addXp(p, Branch.SURVIVAL, Math.min(10, dChests) * 3.0);
		double med = dGapple * 8.0 + dEgapple * 30.0 + dPotions * 4.0 + dMedkit * 6.0;
		if (med > 0) SkillSystem.addXp(p, Branch.MEDICINE, med);
		if (dGapple > 0 || dEgapple > 0) Infection.onCureItem(p, dGapple, dEgapple, 0);
		int dAntibiotics = 0;
		Item anti = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("ceniza", "antibiotics"));
		if (anti != Items.AIR) {
			dAntibiotics = delta(last, "antibiotics", stats.getValue(Stats.ITEM_USED.get(anti)), false);
		}
		if (dAntibiotics > 0) Infection.onCureItem(p, 0, 0, dAntibiotics);
	}

	private static int delta(Map<String, Integer> last, String key, int value, boolean first) {
		Integer before = last.put(key, value);
		if (first || before == null) return 0;
		return Math.max(0, value - before);
	}

	/** +40 de Supervivencia por cada noche entera que aguantas en el Mundo Superior. */
	private static void nightCheck(MinecraftServer server) {
		long time = server.overworld().getDayTime() % 24000L;
		if (time >= 13000 && time < 13020) {
			NIGHT_WATCH.clear();
			for (ServerPlayer p : server.getPlayerList().getPlayers()) {
				if (p.level().dimension() == Level.OVERWORLD && !p.isCreative() && !p.isSpectator()) NIGHT_WATCH.add(p.getUUID());
			}
		} else if (time >= 23000 && time < 23020 && !NIGHT_WATCH.isEmpty()) {
			for (UUID id : NIGHT_WATCH) {
				ServerPlayer p = server.getPlayerList().getPlayer(id);
				if (p != null && p.isAlive() && p.level().dimension() == Level.OVERWORLD) {
					SkillSystem.addXp(p, Branch.SURVIVAL, 40.0);
					p.displayClientMessage(Component.literal("☀ Has sobrevivido a la noche").withStyle(ChatFormatting.YELLOW), true);
				}
			}
			NIGHT_WATCH.clear();
		}
	}

	/** Se llama al morir: quien muere no cuenta como superviviente de esa noche. */
	static void forgetNight(ServerPlayer p) {
		NIGHT_WATCH.remove(p.getUUID());
	}
}
