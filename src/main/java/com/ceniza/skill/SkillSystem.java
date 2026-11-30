package com.ceniza.skill;

import com.ceniza.Ceniza;
import com.ceniza.entity.MutationGate;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleFactory;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Núcleo del árbol de especialidades: datos, experiencia, niveles, nodos, profesiones y comandos. */
public final class SkillSystem {
	public static final AttachmentType<SkillData> DATA = AttachmentRegistry.<SkillData>builder()
		.persistent(SkillData.CODEC)
		.copyOnDeath()
		.initializer(SkillData::new)
		.buildAndRegister(Ceniza.id("skills"));

	/** Multiplicador de experiencia en % (100 = normal). */
	public static final GameRules.Key<GameRules.IntegerValue> XP_MULTIPLIER =
		GameRuleRegistry.register("cenizaMultiplicadorXp", GameRules.Category.PLAYER, GameRuleFactory.createIntRule(100, 0, 10000));
	/** Cuántas ramas pueden pasar del nivel 5. */
	public static final GameRules.Key<GameRules.IntegerValue> MAIN_BRANCHES =
		GameRuleRegistry.register("cenizaRamasPrincipales", GameRules.Category.PLAYER, GameRuleFactory.createIntRule(2, 0, 6));
	/** Experiencia perdida al morir, en milésimas (5 = 0,5 %). Nunca se pierden niveles. */
	public static final GameRules.Key<GameRules.IntegerValue> DEATH_LOSS =
		GameRuleRegistry.register("cenizaPerdidaXpMuerte", GameRules.Category.PLAYER, GameRuleFactory.createIntRule(5, 0, 1000));
	public static final GameRules.Key<GameRules.BooleanValue> PROFESSIONS =
		GameRuleRegistry.register("cenizaProfesiones", GameRules.Category.PLAYER, GameRuleFactory.createBooleanRule(true));
	public static final GameRules.Key<GameRules.BooleanValue> INFECTION =
		GameRuleRegistry.register("cenizaInfeccion", GameRules.Category.PLAYER, GameRuleFactory.createBooleanRule(true));

	private static final Set<UUID> DIRTY = new HashSet<>();

	/** Copia que tiene el cliente de su propio progreso (la rellena el paquete de sincronización). */
	private static volatile SkillData clientView = new SkillData();
	private static volatile UUID clientOwner;
	public static volatile int clientDay;
	public static volatile int clientThreat;

	private SkillSystem() {
	}

	public static void register() {
		SkillNetworking.registerTypes();
		ServerPlayNetworking.registerGlobalReceiver(SkillNetworking.UnlockPayload.TYPE,
			(payload, ctx) -> ctx.server().execute(() -> unlock(ctx.player(), payload.node())));
		ServerPlayNetworking.registerGlobalReceiver(SkillNetworking.ChooseProfessionPayload.TYPE,
			(payload, ctx) -> ctx.server().execute(() -> chooseProfession(ctx.player(), payload.profession())));

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ServerPlayer player = handler.player;
			SkillEffects.refresh(player);
			float hp = get(player).savedHealth;
			if (hp > player.getHealth() && player.isAlive()) player.setHealth(Math.min(hp, player.getMaxHealth()));
			sync(player);
			SkillData data = get(player);
			if (!data.professionChosen && server.getGameRules().getBoolean(PROFESSIONS)) {
				ServerPlayNetworking.send(player, new SkillNetworking.OpenProfessionPayload());
			}
		});
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
			if (!alive) {
				onDeath(newPlayer);
			}
			SkillEffects.refresh(newPlayer);
			sync(newPlayer);
		});
		ServerTickEvents.END_SERVER_TICK.register(SkillSystem::tick);
		CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> dispatcher.register(command()));

		MutationGate.setThreatTierProvider(CenizaProgress::threatTier);
		SkillEffects.register();
		SkillXp.register();
		SkillCombat.register();
		Infection.register();
		Ceniza.LOGGER.info("Árbol de especialidades listo");
	}

	// ------------------------------------------------------------------ acceso

	public static SkillData get(Player player) {
		if (player.level().isClientSide()) {
			return player.getUUID().equals(clientOwner) ? clientView : EMPTY;
		}
		return player.getAttachedOrCreate(DATA);
	}

	private static final SkillData EMPTY = new SkillData();

	/** Lo llama el cliente al recibir la sincronización. */
	public static void setClientView(UUID owner, SkillData data, int day, int threat) {
		clientOwner = owner;
		clientView = data;
		clientDay = day;
		clientThreat = threat;
	}

	public static SkillData clientView() {
		return clientView;
	}

	public static void markDirty(ServerPlayer player) {
		DIRTY.add(player.getUUID());
	}

	public static void sync(ServerPlayer player) {
		DIRTY.remove(player.getUUID());
		SkillData data = get(player);
		int day = (int) MutationGate.serverDay(player.serverLevel());
		int threat = MutationGate.tier(player.serverLevel(), player.blockPosition());
		ServerPlayNetworking.send(player, new SkillNetworking.SyncPayload(SkillNetworking.SyncPayload.encode(data), day, threat));
	}

	private static void tick(MinecraftServer server) {
		if (server.getTickCount() % 10 == 0 && !DIRTY.isEmpty()) {
			for (UUID id : Set.copyOf(DIRTY)) {
				ServerPlayer p = server.getPlayerList().getPlayer(id);
				if (p != null) sync(p);
			}
			DIRTY.clear();
		}
		if (server.getTickCount() % 20 == 0) {
			for (ServerPlayer p : server.getPlayerList().getPlayers()) {
				if (p.isAlive()) get(p).savedHealth = p.getHealth();
			}
		}
		if (server.getTickCount() % 100 == 0) {
			for (ServerPlayer p : server.getPlayerList().getPlayers()) sync(p);
		}
	}

	// ------------------------------------------------------------------ experiencia

	/**
	 * Suma experiencia a una rama (ya multiplicada por la regla del servidor). Admite fracciones:
	 * se acumulan hasta sumar un punto entero.
	 */
	public static void addXp(ServerPlayer player, Branch branch, double amount) {
		if (amount <= 0 || player.isSpectator()) return;
		amount *= player.server.getGameRules().getInt(XP_MULTIPLIER) / 100.0;
		SkillData data = get(player);
		int i = branch.ordinal();
		data.fraction[i] += amount;
		long whole = (long) Math.floor(data.fraction[i]);
		if (whole <= 0) return;
		data.fraction[i] -= whole;
		giveXp(player, data, branch, whole, true);
	}

	/** Suma experiencia entera sin multiplicadores (comandos, profesión). */
	public static void giveXp(ServerPlayer player, SkillData data, Branch branch, long amount, boolean notify) {
		int i = branch.ordinal();
		long before = data.xp[i];
		int levelBefore = SkillLevels.levelFor(before);
		long after = Math.min(SkillLevels.xpFor(SkillLevels.MAX_LEVEL), before + amount);
		int cap = player.server.getGameRules().getInt(MAIN_BRANCHES);
		if (SkillLevels.levelFor(after) > SkillLevels.SECONDARY_CAP && levelBefore <= SkillLevels.SECONDARY_CAP && data.mainBranches() >= cap) {
			long limit = SkillLevels.xpFor(SkillLevels.SECONDARY_CAP + 1) - 1;
			if (before < limit && notify) {
				player.sendSystemMessage(Component.literal("✦ " + branch.title + " ha llegado al tope de rama secundaria (nivel 5). Ya tienes "
					+ cap + " especialidades principales.").withStyle(ChatFormatting.GOLD));
			}
			after = Math.min(after, limit);
		}
		if (after <= before) return;
		data.xp[i] = after;
		int levelAfter = SkillLevels.levelFor(after);
		markDirty(player);
		if (notify) {
			ServerPlayNetworking.send(player, new SkillNetworking.XpPayload((byte) i, (int) Math.min(Integer.MAX_VALUE, after - before), levelAfter > levelBefore));
		}
		if (levelAfter > levelBefore) {
			onLevelUp(player, data, branch, levelAfter);
		}
	}

	private static void onLevelUp(ServerPlayer player, SkillData data, Branch branch, int level) {
		MutableComponent msg = Component.literal("✦ " + branch.title + " sube a nivel " + level + "! ")
			.withStyle(s -> s.withColor(branch.color).withBold(true));
		msg.append(Component.literal("Tienes " + data.points(branch) + " punto(s) para el árbol (tecla P).").withStyle(ChatFormatting.GRAY));
		if (level == SkillLevels.SECONDARY_CAP + 1) {
			msg.append(Component.literal("\nAhora es una de tus especialidades principales.").withStyle(ChatFormatting.GOLD));
		}
		var unlocks = RecipeGates.unlockedAt(branch, level);
		if (!unlocks.isEmpty()) {
			msg.append(Component.literal("\n  Nuevas recetas en las mesas: ").withStyle(ChatFormatting.AQUA));
			for (int k = 0; k < unlocks.size(); k++) {
				if (k > 0) msg.append(Component.literal(", ").withStyle(ChatFormatting.AQUA));
				msg.append(Component.translatable(BuiltInRegistries.ITEM.get(unlocks.get(k)).getDescriptionId()).withStyle(ChatFormatting.AQUA));
			}
		}
		player.sendSystemMessage(msg);
		player.playNotifySound(SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8F, 1.1F);
	}

	private static void onDeath(ServerPlayer player) {
		SkillXp.forgetNight(player);
		SkillData data = get(player);
		int perMil = player.server.getGameRules().getInt(DEATH_LOSS);
		long lost = 0;
		if (perMil > 0) {
			for (Branch b : Branch.values()) {
				long xp = data.xp[b.ordinal()];
				long floor = SkillLevels.xpFor(SkillLevels.levelFor(xp));
				long loss = Math.min(xp - floor, Math.round(xp * perMil / 1000.0));
				data.xp[b.ordinal()] = xp - loss;
				lost += loss;
			}
		}
		if (data.infection > 0) {
			data.infection = 0;
		}
		if (lost > 0) {
			player.sendSystemMessage(Component.literal("Has perdido " + lost + " de experiencia de especialidades al morir (nunca se pierden niveles).")
				.withStyle(ChatFormatting.DARK_GRAY));
		}
		markDirty(player);
	}

	// ------------------------------------------------------------------ nodos y profesión

	public static void unlock(ServerPlayer player, String nodeId) {
		SkillNode node = SkillNode.byId(nodeId);
		if (node == null) return;
		SkillData data = get(player);
		String reason = data.blockReason(node);
		if (reason != null) {
			player.displayClientMessage(Component.literal(reason).withStyle(ChatFormatting.RED), true);
			return;
		}
		data.nodes.add(node);
		SkillEffects.refresh(player);
		sync(player);
		player.playNotifySound(SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.8F, 1.2F);
		player.displayClientMessage(Component.literal("Desbloqueado: " + node.title).withStyle(s -> s.withColor(node.branch.color)), true);
	}

	public static void chooseProfession(ServerPlayer player, String id) {
		SkillData data = get(player);
		if (data.professionChosen) return;
		data.professionChosen = true;
		Profession prof = Profession.byId(id);
		if (prof != null) {
			data.profession = prof.id;
			long target = SkillLevels.xpFor(Profession.START_LEVEL);
			long have = data.xp(prof.branch);
			if (have < target) giveXp(player, data, prof.branch, target - have, false);
			player.sendSystemMessage(Component.literal("Antes de la plaga eras " + prof.title.toLowerCase() + ". Empiezas con "
				+ prof.branch.title + " nivel " + Profession.START_LEVEL + ". Abre tu árbol con la tecla P.").withStyle(s -> s.withColor(prof.branch.color)));
		} else {
			player.sendSystemMessage(Component.literal("Empiezas sin profesión. Abre tu árbol con la tecla P.").withStyle(ChatFormatting.GRAY));
		}
		sync(player);
	}

	// ------------------------------------------------------------------ comandos

	private static LiteralArgumentBuilder<CommandSourceStack> command() {
		return Commands.literal("especialidades")
			.executes(ctx -> summary(ctx.getSource(), ctx.getSource().getPlayerOrException()))
			.then(Commands.literal("profesion").executes(ctx -> {
				ServerPlayer p = ctx.getSource().getPlayerOrException();
				if (get(p).professionChosen) {
					ctx.getSource().sendFailure(Component.literal("Ya elegiste profesión."));
					return 0;
				}
				ServerPlayNetworking.send(p, new SkillNetworking.OpenProfessionPayload());
				return 1;
			}))
			.then(Commands.literal("olvidar").executes(ctx -> forget(ctx.getSource().getPlayerOrException())))
			.then(Commands.literal("xp").requires(s -> s.hasPermission(2))
				.then(Commands.argument("rama", StringArgumentType.word()).suggests((c, b) -> {
						for (Branch br : Branch.values()) b.suggest(br.id);
						return b.buildFuture();
					})
					.then(Commands.argument("cantidad", IntegerArgumentType.integer(1))
						.executes(ctx -> xpCommand(ctx, ctx.getSource().getPlayerOrException()))
						.then(Commands.argument("jugador", EntityArgument.player())
							.executes(ctx -> xpCommand(ctx, EntityArgument.getPlayer(ctx, "jugador")))))))
			.then(Commands.literal("nivel").requires(s -> s.hasPermission(2))
				.then(Commands.argument("rama", StringArgumentType.word()).suggests((c, b) -> {
						for (Branch br : Branch.values()) b.suggest(br.id);
						return b.buildFuture();
					})
					.then(Commands.argument("nivel", IntegerArgumentType.integer(0, SkillLevels.MAX_LEVEL))
						.executes(ctx -> levelCommand(ctx, ctx.getSource().getPlayerOrException()))
						.then(Commands.argument("jugador", EntityArgument.player())
							.executes(ctx -> levelCommand(ctx, EntityArgument.getPlayer(ctx, "jugador")))))))
			.then(Commands.literal("reiniciar").requires(s -> s.hasPermission(2))
				.executes(ctx -> reset(ctx.getSource(), ctx.getSource().getPlayerOrException()))
				.then(Commands.argument("jugador", EntityArgument.player())
					.executes(ctx -> reset(ctx.getSource(), EntityArgument.getPlayer(ctx, "jugador")))))
			.then(Commands.literal("infeccion").requires(s -> s.hasPermission(2))
				.then(Commands.argument("porcentaje", IntegerArgumentType.integer(0, 100))
					.executes(ctx -> {
						ServerPlayer p = ctx.getSource().getPlayerOrException();
						int pct = IntegerArgumentType.getInteger(ctx, "porcentaje");
						get(p).infection = pct == 0 ? 0 : Math.max(1, SkillData.INFECTION_MAX * pct / 100);
						sync(p);
						ctx.getSource().sendSuccess(() -> Component.literal("Infección al " + pct + " %."), true);
						return 1;
					})));
	}

	private static Branch branchArg(CommandContext<CommandSourceStack> ctx) {
		Branch b = Branch.byId(StringArgumentType.getString(ctx, "rama"));
		if (b == null) {
			ctx.getSource().sendFailure(Component.literal("Rama desconocida. Usa: balistica, ingenieria, genetica, explosivos, medicina, supervivencia."));
		}
		return b;
	}

	private static int xpCommand(CommandContext<CommandSourceStack> ctx, ServerPlayer target) {
		Branch b = branchArg(ctx);
		if (b == null) return 0;
		int amount = IntegerArgumentType.getInteger(ctx, "cantidad");
		giveXp(target, get(target), b, amount, true);
		ctx.getSource().sendSuccess(() -> Component.literal("+" + amount + " de " + b.title + " para " + target.getScoreboardName()), true);
		return 1;
	}

	private static int levelCommand(CommandContext<CommandSourceStack> ctx, ServerPlayer target) {
		Branch b = branchArg(ctx);
		if (b == null) return 0;
		int level = IntegerArgumentType.getInteger(ctx, "nivel");
		SkillData data = get(target);
		data.xp[b.ordinal()] = SkillLevels.xpFor(level);
		while (data.spent(b) > level) {
			data.nodes.stream().filter(n -> n.branch == b).findFirst().ifPresent(data.nodes::remove);
		}
		SkillEffects.refresh(target);
		sync(target);
		ctx.getSource().sendSuccess(() -> Component.literal(b.title + " de " + target.getScoreboardName() + " puesto a nivel " + level), true);
		return 1;
	}

	private static int reset(CommandSourceStack source, ServerPlayer target) {
		get(target).nodes.clear();
		SkillEffects.refresh(target);
		sync(target);
		source.sendSuccess(() -> Component.literal("Nodos de " + target.getScoreboardName() + " reiniciados (se devuelven los puntos)."), true);
		return 1;
	}

	/** Reinicio caro: cuesta 30 niveles de experiencia normal (gratis en creativo). */
	private static int forget(ServerPlayer player) {
		SkillData data = get(player);
		if (data.nodes.isEmpty()) {
			player.sendSystemMessage(Component.literal("No tienes nodos que olvidar.").withStyle(ChatFormatting.GRAY));
			return 0;
		}
		if (!player.getAbilities().instabuild) {
			if (player.experienceLevel < 30) {
				player.sendSystemMessage(Component.literal("Olvidar tu árbol cuesta 30 niveles de experiencia (tienes " + player.experienceLevel + ").")
					.withStyle(ChatFormatting.RED));
				return 0;
			}
			player.giveExperienceLevels(-30);
		}
		data.nodes.clear();
		SkillEffects.refresh(player);
		sync(player);
		player.sendSystemMessage(Component.literal("Has olvidado tu árbol: todos tus puntos vuelven a estar libres.").withStyle(ChatFormatting.LIGHT_PURPLE));
		return 1;
	}

	private static int summary(CommandSourceStack source, ServerPlayer player) throws CommandSyntaxException {
		SkillData data = get(player);
		MutableComponent msg = Component.literal("— Especialidades de " + player.getScoreboardName() + " —").withStyle(ChatFormatting.GOLD);
		Profession prof = Profession.byId(data.profession);
		msg.append(Component.literal("\nProfesión: " + (prof == null ? "ninguna" : prof.title)).withStyle(ChatFormatting.GRAY));
		for (Branch b : Branch.values()) {
			int lvl = data.level(b);
			msg.append(Component.literal("\n" + b.title + ": nivel " + lvl + (lvl >= SkillLevels.MAX_LEVEL ? " (máximo)" : " · "
				+ data.xp(b) + "/" + SkillLevels.xpFor(lvl + 1) + " xp") + " · " + data.points(b) + " punto(s)")
				.withStyle(s -> s.withColor(b.color)));
		}
		msg.append(Component.literal("\nNivel total: " + data.totalLevel() + " · Amenaza aquí: "
			+ MutationGate.tier(player.serverLevel(), player.blockPosition()) + "/5").withStyle(ChatFormatting.DARK_RED));
		source.sendSystemMessage(msg);
		return 1;
	}
}
