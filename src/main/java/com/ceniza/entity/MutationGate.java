package com.ceniza.entity;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.ToIntBiFunction;

/**
 * La plaga avanza: las mutaciones no existen al principio. Cada una exige un "tier de amenaza" (0-5)
 * que sube con los días del servidor y, si el árbol de especialidades está instalado, con el nivel
 * de los jugadores cercanos (ese hilo registra su cálculo con {@link #setThreatTierProvider}).
 * Sin proveedor se usa solo el día: 0-4 nada, 5 tier 1, 12 tier 2, 20 tier 3, 35 tier 4, 50 tier 5.
 */
public final class MutationGate {
	/** Requisito de una mutación: tier mínimo y dónde aparece (texto para el jugador). */
	public record Rule(String name, int tier, String where) {
	}

	private static final Map<EntityType<?>, Rule> RULES = new LinkedHashMap<>();
	private static final int[] DAY_TIERS = {5, 12, 20, 35, 50};
	private static ToIntBiFunction<ServerLevel, BlockPos> provider;
	private static final Map<UUID, Integer> LAST_TIER = new HashMap<>();

	private MutationGate() {
	}

	/** Lo llama el sistema de progreso (árbol de especialidades) para combinar días y niveles. */
	public static void setThreatTierProvider(ToIntBiFunction<ServerLevel, BlockPos> threatTier) {
		provider = threatTier;
	}

	static void rule(EntityType<?> type, String name, int tier, String where) {
		RULES.put(type, new Rule(name, tier, where));
	}

	public static Map<EntityType<?>, Rule> rules() {
		return RULES;
	}

	public static long serverDay(ServerLevel level) {
		return level.getServer().overworld().getDayTime() / 24000L;
	}

	public static int dayTier(long day) {
		int tier = 0;
		for (int threshold : DAY_TIERS) {
			if (day >= threshold) {
				tier++;
			}
		}
		return tier;
	}

	/** Tier de amenaza en ese punto (0-5). */
	public static int tier(ServerLevel level, BlockPos pos) {
		if (provider != null) {
			try {
				return Math.max(0, Math.min(5, provider.applyAsInt(level, pos)));
			} catch (RuntimeException ignored) {
				// si el proveedor falla, la plaga sigue por días
			}
		}
		return dayTier(serverDay(level));
	}

	/**
	 * ¿Puede aparecer aquí y ahora esta mutación? Exige su tier; cada tier por encima del mínimo
	 * la hace más frecuente (35 %, 55 %, 75 %, 95 %).
	 */
	public static boolean allows(EntityType<?> type, ServerLevel level, BlockPos pos, RandomSource random) {
		Rule rule = RULES.get(type);
		if (rule == null) {
			return true;
		}
		int tier = tier(level, pos);
		if (tier < rule.tier()) {
			return false;
		}
		float chance = Math.min(0.95F, 0.35F + 0.2F * (tier - rule.tier()));
		return random.nextFloat() < chance;
	}

	// ------------------------------------------------------------------ avisos y /plaga
	static void registerEvents() {
		ServerTickEvents.END_SERVER_TICK.register(MutationGate::tick);
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
			dispatcher.register(Commands.literal("plaga").executes(ctx -> {
				ServerPlayer player = ctx.getSource().getPlayer();
				ServerLevel level = ctx.getSource().getLevel();
				BlockPos pos = BlockPos.containing(ctx.getSource().getPosition());
				ctx.getSource().sendSystemMessage(status(level, pos));
				return player == null ? 0 : 1;
			})));
	}

	private static void tick(MinecraftServer server) {
		if (server.getTickCount() % 100 != 0) {
			return;
		}
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			int tier = tier(player.serverLevel(), player.blockPosition());
			Integer last = LAST_TIER.put(player.getUUID(), tier);
			if (last != null && tier > last) {
				announce(player, last, tier);
			}
		}
		LAST_TIER.keySet().removeIf(id -> server.getPlayerList().getPlayer(id) == null);
	}

	private static void announce(ServerPlayer player, int from, int to) {
		MutableComponent msg = Component.literal("☣ La plaga avanza (amenaza " + to + "/5). ").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD);
		boolean any = false;
		for (Rule rule : RULES.values()) {
			if (rule.tier() > from && rule.tier() <= to) {
				msg.append(Component.literal(any ? ", " : "Nuevas mutaciones: ").withStyle(ChatFormatting.GRAY));
				msg.append(Component.literal(rule.name()).withStyle(ChatFormatting.GOLD));
				msg.append(Component.literal(" (" + rule.where() + ")").withStyle(ChatFormatting.DARK_GRAY));
				any = true;
			}
		}
		if (!any) {
			msg.append(Component.literal("Las mutaciones salen más a menudo.").withStyle(ChatFormatting.GRAY));
		}
		player.sendSystemMessage(msg);
		player.playNotifySound(SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.5F, 0.6F);
	}

	private static Component status(ServerLevel level, BlockPos pos) {
		long day = serverDay(level);
		int tier = tier(level, pos);
		MutableComponent msg = Component.literal("☣ Día " + day + " de la plaga · amenaza " + tier + "/5")
			.withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD);
		if (provider == null && tier < 5) {
			msg.append(Component.literal("\nSiguiente nivel de amenaza el día " + DAY_TIERS[tier] + ".").withStyle(ChatFormatting.GRAY));
		}
		for (Rule rule : RULES.values()) {
			boolean open = tier >= rule.tier();
			msg.append(Component.literal("\n" + (open ? "✔ " : "✖ ")).withStyle(open ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
			msg.append(Component.literal(rule.name()).withStyle(open ? ChatFormatting.GOLD : ChatFormatting.GRAY));
			msg.append(Component.literal(" · amenaza " + rule.tier() + " · " + rule.where()).withStyle(ChatFormatting.DARK_GRAY));
		}
		return msg;
	}
}
