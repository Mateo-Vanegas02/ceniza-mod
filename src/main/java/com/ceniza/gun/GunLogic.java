package com.ceniza.gun;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.ceniza.Ceniza;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Lógica de servidor: disparo, proyectiles, lanzallamas, recarga y ruido que atrae zombis. */
public final class GunLogic {
	public static final ResourceKey<DamageType> BULLET = ResourceKey.create(Registries.DAMAGE_TYPE, Ceniza.id("bullet"));

	private static final DustParticleOptions TRACER = new DustParticleOptions(new Vector3f(1.0F, 0.86F, 0.45F), 0.45F);
	private static final DustParticleOptions FLASH = new DustParticleOptions(new Vector3f(1.0F, 0.75F, 0.25F), 1.1F);
	private static final DustParticleOptions BLOOD = new DustParticleOptions(new Vector3f(0.35F, 0.05F, 0.05F), 1.0F);

	private static final Map<UUID, Long> LAST_SHOT = new HashMap<>();
	private static final Map<UUID, ReloadTask> RELOADS = new HashMap<>();
	/** Mantenimiento en curso (mismo formato que la recarga: hueco, arma y fin). */
	private static final Map<UUID, ReloadTask> MAINTAIN = new HashMap<>();
	public static final int MAINTAIN_TICKS = 60;
	/** Dispersión acumulada por disparar seguido (grados). Se disipa cada tick. */
	private static final Map<UUID, Float> BLOOM = new HashMap<>();
	private static final List<DelayedSound> DELAYED = new ArrayList<>();

	private GunLogic() {
	}

	private static final class ReloadTask {
		final int slot;
		final GunItem gun;
		long nextTime;

		ReloadTask(int slot, GunItem gun, long nextTime) {
			this.slot = slot;
			this.gun = gun;
			this.nextTime = nextTime;
		}
	}

	private record DelayedSound(ServerLevel level, UUID player, SoundEvent sound, long time) {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(GunLogic::tick);
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			UUID id = handler.player.getUUID();
			LAST_SHOT.remove(id);
			RELOADS.remove(id);
			MAINTAIN.remove(id);
			BLOOM.remove(id);
		});
	}

	// ------------------------------------------------------------------ disparo

	public static void shoot(ServerPlayer player, float pitch, float yaw) {
		ItemStack stack = player.getMainHandItem();
		if (!(stack.getItem() instanceof GunItem gun) || player.isSpectator() || !player.isAlive()) {
			return;
		}
		GunType type = gun.type();
		if (type.isDrawn() && type.projectile() == GunType.Projectile.ARROW) {
			return; // el arco dispara al soltar el clic derecho
		}
		GunStats stats = GunStats.of(stack, player);
		ServerLevel level = player.serverLevel();
		long now = level.getGameTime();
		UUID id = player.getUUID();
		if (MAINTAIN.containsKey(id)) {
			return;
		}

		// Cadencia: margen de 1 tick por la latencia.
		Long last = LAST_SHOT.get(id);
		int cooldown = type.cooldownTicks();
		if (last != null && now - last < Math.max(1, cooldown - 1)) {
			return;
		}

		// Disparar corta la recarga cartucho a cartucho; con cargador hay que esperar.
		if (RELOADS.containsKey(id)) {
			if (!type.reloadPerShell()) {
				return;
			}
			cancelReload(player);
		}
		if (player.getCooldowns().isOnCooldown(gun)) {
			return;
		}

		if (GunItem.jammed(stack)) {
			player.playNotifySound(ModSounds.JAM, SoundSource.PLAYERS, 0.9F, 0.7F);
			player.displayClientMessage(Component.literal("¡Encasquillada! Pulsa R para despejarla"), true);
			LAST_SHOT.put(id, now + 6);
			return;
		}
		if (stats.condition <= 0.0F) {
			player.playNotifySound(ModSounds.JAM, SoundSource.PLAYERS, 0.9F, 0.5F);
			player.displayClientMessage(Component.literal("Arma inservible: haz mantenimiento (V con un kit) o llévala al banco de armero"), true);
			LAST_SHOT.put(id, now + 10);
			return;
		}
		if (type.isDrawn() && !GunItem.cocked(stack)) {
			player.displayClientMessage(Component.literal("Tensa la ballesta: mantén clic derecho"), true);
			LAST_SHOT.put(id, now);
			return;
		}
		int ammo = GunItem.loadedAmmo(stack);
		if (ammo <= 0) {
			player.playNotifySound(ModSounds.DRY_FIRE, SoundSource.PLAYERS, 0.8F, 1.0F);
			player.displayClientMessage(Component.literal("Sin munición · pulsa R para recargar"), true);
			LAST_SHOT.put(id, now);
			return;
		}
		int shots = Math.min(type.shotsPerTick(), ammo);
		stack.set(ModComponents.LOADED_AMMO, ammo - shots);
		LAST_SHOT.put(id, now);
		if (type.isDrawn()) {
			stack.remove(ModComponents.COCKED);
		}
		GunItem.wear(stack, type, shots, PlayerGunModifiers.wear(player));
		// Por debajo del 50 % de estado el arma puede encasquillarse (hasta un 6 % por disparo).
		if (stats.wear > 0 && type.projectile() != GunType.Projectile.FLAME && player.getRandom().nextFloat() < 0.06F * stats.wear * PlayerGunModifiers.jamChance(player)) {
			stack.set(ModComponents.JAMMED, true);
			level.playSound(null, player.getX(), player.getEyeY(), player.getZ(), ModSounds.JAM, SoundSource.PLAYERS, 1.0F, 0.6F);
			player.displayClientMessage(Component.literal("¡Encasquillada! Pulsa R para despejarla"), true);
		}

		pitch = Mth.clamp(pitch, -90.0F, 90.0F);
		boolean aiming = player.isUsingItem() && player.getUseItem() == stack;
		if (type.isDrawn() && stack.getItem() == gun) {
			aiming = player.isUsingItem();
		}
		float spread = aiming ? stats.aimSpread : stats.hipSpread;
		if (player.isCrouching()) spread *= 0.7F;
		if (!player.onGround()) spread *= 2.0F;
		if (player.isSprinting()) spread *= 1.5F;
		if (type.needsBrace() && !player.isCrouching()) spread *= 4.0F;
		float bloom = BLOOM.getOrDefault(id, 0.0F);
		spread += bloom * (aiming ? 0.5F : 1.0F);
		float bloomAdd = 0.12F * type.recoilVertical() * PlayerGunModifiers.recoil(player) * (player.isCrouching() ? stats.braced : 1.0F);
		BLOOM.put(id, Math.min(bloom + bloomAdd * shots, Math.max(1.5F, type.hipSpread() * 1.5F)));

		Vec3 eye = player.getEyePosition();
		Vec3 look = Vec3.directionFromRotation(pitch, yaw);
		Vec3 right = look.cross(new Vec3(0, 1, 0)).normalize();
		Vec3 muzzle = eye.add(look.scale(0.9)).add(right.scale(0.28)).add(0, -0.14, 0);
		RandomSource random = player.getRandom();

		switch (type.projectile()) {
			case BULLET -> {
				for (int s = 0; s < shots; s++) {
					fireBullets(player, level, type, stats, pitch, yaw, spread, eye, muzzle, look, random, s == 0);
				}
			}
			case FLAME -> fireFlame(player, level, stats, eye, look, muzzle, random);
			case ARROW -> {
				Arrow arrow = new Arrow(level, player, new ItemStack(Items.ARROW), null);
				arrow.setBaseDamage(stats.damage / 3.0);
				arrow.pickup = player.getAbilities().instabuild ? AbstractArrow.Pickup.CREATIVE_ONLY : AbstractArrow.Pickup.ALLOWED;
				arrow.shootFromRotation(player, pitch, yaw, 0.0F, 3.2F, spread);
				arrow.setCritArrow(aiming);
				level.addFreshEntity(arrow);
			}
			default -> {
				float speed = switch (type.projectile()) {
					case ROCKET -> 1.6F;
					case GRENADE -> 1.5F;
					case FLARE -> 2.0F;
					case BOLT -> 3.6F;
					default -> 2.6F;
				};
				GunProjectile p = new GunProjectile(level, player, type.projectile(), new ItemStack(type.ammo()), stats.damage);
				p.setPos(muzzle.x, muzzle.y, muzzle.z);
				p.shootFromRotation(player, pitch, yaw, 0.0F, speed, spread);
				p.gunType = type;
				p.origin = muzzle;
				level.addFreshEntity(p);
				if (type.projectile() == GunType.Projectile.ROCKET) {
					// Chorro trasero del lanzacohetes.
					Vec3 back = eye.subtract(look.scale(1.2));
					level.sendParticles(ParticleTypes.LARGE_SMOKE, back.x, back.y, back.z, 12, 0.2, 0.2, 0.2, 0.05);
					level.sendParticles(ParticleTypes.FLAME, back.x, back.y, back.z, 6, 0.1, 0.1, 0.1, 0.05);
				}
			}
		}

		// Fogonazo y humo (el silenciador y el apagallamas los quitan).
		if (type.projectile() != GunType.Projectile.FLAME && type.projectile() != GunType.Projectile.ARROW
			&& type.projectile() != GunType.Projectile.BOLT && type.projectile() != GunType.Projectile.HARPOON) {
			if (stats.flash) {
				level.sendParticles(FLASH, muzzle.x, muzzle.y, muzzle.z, 3, 0.03, 0.03, 0.03, 0.0);
				level.sendParticles(ParticleTypes.SMALL_FLAME, muzzle.x, muzzle.y, muzzle.z, 1, 0.01, 0.01, 0.01, 0.005);
			}
			level.sendParticles(ParticleTypes.SMOKE, muzzle.x, muzzle.y, muzzle.z, type.pellets() > 1 ? 5 : 2, 0.04, 0.04, 0.04, 0.01);
		}

		// Sonido: el lanzallamas suena a ráfagas para no saturar.
		if (type.projectile() != GunType.Projectile.FLAME || now % 4 == 0) {
			float pitchVariance = 0.94F + random.nextFloat() * 0.12F;
			float volume = stats.quiet ? 1.0F : type.projectile() == GunType.Projectile.BULLET ? 3.0F : 1.6F;
			level.playSound(null, player.getX(), player.getEyeY(), player.getZ(), ModSounds.shot(type, stats.quiet), SoundSource.PLAYERS, volume, pitchVariance);
		}
		SoundEvent action = switch (type.action()) {
			case PUMP -> ModSounds.SHOTGUN_PUMP;
			case LEVER -> ModSounds.LEVER_CYCLE;
			case BOLT -> ModSounds.BOLT_CYCLE;
			default -> null;
		};
		if (action != null && ammo - shots > 0) {
			DELAYED.add(new DelayedSound(level, id, action, now + (type.action() == GunType.Action.BOLT ? 9 : 7)));
		}

		alertZombies(level, player, stats.noise);
	}

	private static void fireBullets(ServerPlayer player, ServerLevel level, GunType type, GunStats stats, float pitch, float yaw,
		float spread, Vec3 eye, Vec3 muzzle, Vec3 look, RandomSource random, boolean tracers) {
		DamageSource source = new DamageSource(
			level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(BULLET), player, player);
		Map<Entity, Float> damage = new LinkedHashMap<>();
		Map<Entity, Double> hitDist = new java.util.HashMap<>();
		java.util.Set<Entity> headHits = new java.util.HashSet<>();
		boolean headshot = false;
		double v = Math.max(4.0, type.velocity());
		double g = GunType.BULLET_GRAVITY;
		// Puesta a cero: el cañón apunta un poco hacia arriba para que la bala cruce la línea de mira a esa distancia.
		double zero = Math.min(type.zeroDistance(), stats.range);
		double lift = 0.5 * g * (zero / v) * (zero / v) / zero;

		for (int i = 0; i < type.pellets(); i++) {
			Vec3 dir = applySpread(pitch, yaw, spread, random);
			Vec3 vel = dir.scale(v).add(0, lift * v, 0);
			Vec3 pos = eye;
			double travelled = 0;
			Vec3 hitPos = null;
			List<Vec3> path = new ArrayList<>();
			path.add(muzzle);
			while (travelled < stats.range && hitPos == null) {
				double frac = Math.min(1.0, (stats.range - travelled) / vel.length());
				Vec3 next = pos.add(vel.scale(frac));
				BlockHitResult blockHit = level.clip(new ClipContext(pos, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
				Vec3 segEnd = blockHit.getType() == HitResult.Type.MISS ? next : blockHit.getLocation();
				AABB box = new AABB(pos, segEnd).inflate(1.0);
				EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(player, pos, segEnd, box,
					e -> !e.isSpectator() && e.isPickable() && e != player && !player.isPassengerOfSameVehicle(e),
					pos.distanceToSqr(segEnd));
				if (entityHit != null) {
					Entity target = entityHit.getEntity();
					hitPos = entityHit.getLocation();
					double dist = travelled + pos.distanceTo(hitPos);
					float dmg = stats.damage * falloff(dist, stats.range);
					boolean head = target instanceof LivingEntity living && hitPos.y - living.getY() > living.getBbHeight() * 0.75;
					if (head) {
						dmg *= type.headshotMultiplier();
						headshot = true;
						headHits.add(target);
					}
					damage.merge(target, dmg, Float::sum);
					hitDist.merge(target, dist, Math::max);
					level.sendParticles(head ? ParticleTypes.CRIT : BLOOD, hitPos.x, hitPos.y, hitPos.z, head ? 6 : 4, 0.08, 0.08, 0.08, 0.15);
				} else if (blockHit.getType() == HitResult.Type.BLOCK) {
					hitPos = segEnd;
					impactBlock(level, blockHit, type.damage() >= 25);
				}
				travelled += vel.length() * frac;
				path.add(hitPos != null ? hitPos : next);
				pos = next;
				vel = vel.add(0, -g * frac, 0);
			}
			if (tracers && i < 3) {
				for (int k = 0; k + 1 < path.size(); k++) {
					tracer(level, path.get(k), path.get(k + 1));
				}
			}
		}

		int feedback = -1;
		for (Map.Entry<Entity, Float> entry : damage.entrySet()) {
			Entity target = entry.getKey();
			Vec3 motion = target.getDeltaMovement();
			target.invulnerableTime = 0;
			if (target.hurt(source, entry.getValue())) {
				// Empuje proporcional al daño en vez del retroceso de un puñetazo.
				Vec3 push = look.multiply(1, 0, 1).normalize().scale(Math.min(0.5, 0.04 * entry.getValue() / 5.0));
				target.setDeltaMovement(motion.add(push));
				target.hurtMarked = true;
				feedback = Math.max(feedback, !target.isAlive() ? 2 : headshot ? 1 : 0);
				GunEvents.HIT.invoker().onHit(player, type, target, hitDist.getOrDefault(target, 0.0), headHits.contains(target),
					entry.getValue(), !target.isAlive());
			}
		}
		if (headshot) {
			player.playNotifySound(SoundEvents.ARROW_HIT_PLAYER, SoundSource.PLAYERS, 0.45F, 1.6F);
		}
		if (feedback >= 0) {
			hitFeedback(player, feedback);
		}
	}

	/** Avisa al cliente para dibujar el marcador de impacto (0 cuerpo, 1 cabeza, 2 muerto). */
	public static void hitFeedback(ServerPlayer player, int kind) {
		net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, new GunNetworking.HitPayload((byte) kind));
	}

	/** Arco: dispara al soltar, con la fuerza según lo tensado. */
	public static void fireBow(ServerPlayer player, ItemStack stack, float power) {
		GunItem gun = (GunItem) stack.getItem();
		GunType type = gun.type();
		GunStats stats = GunStats.of(stack, player);
		ServerLevel level = player.serverLevel();
		boolean creative = player.getAbilities().instabuild;
		if (!creative && takeAmmo(player, type.ammo(), 1) < 1) {
			return;
		}
		Arrow arrow = new Arrow(level, player, new ItemStack(Items.ARROW), stack);
		arrow.setBaseDamage(stats.damage / 3.0 * (0.4 + 0.6 * power));
		arrow.pickup = creative ? AbstractArrow.Pickup.CREATIVE_ONLY : AbstractArrow.Pickup.ALLOWED;
		arrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 3.4F * power, stats.aimSpread * (2.0F - power));
		arrow.setCritArrow(power >= 1.0F);
		level.addFreshEntity(arrow);
		level.playSound(null, player.getX(), player.getEyeY(), player.getZ(), ModSounds.shot(type, false), SoundSource.PLAYERS,
			1.0F, 0.9F + power * 0.2F);
		GunItem.wear(stack, type, 1);
		alertZombies(level, player, stats.noise * 0.5);
	}

	/** Lanzallamas: cono de 8 bloques que prende fuego a todo lo que toca. */
	private static void fireFlame(ServerPlayer player, ServerLevel level, GunStats stats, Vec3 eye, Vec3 look, Vec3 muzzle, RandomSource random) {
		double range = stats.range;
		for (int i = 0; i < 6; i++) {
			Vec3 v = look.add((random.nextDouble() - 0.5) * 0.25, (random.nextDouble() - 0.5) * 0.25, (random.nextDouble() - 0.5) * 0.25)
				.normalize().scale(0.45 + random.nextDouble() * 0.25);
			level.sendParticles(ParticleTypes.FLAME, muzzle.x, muzzle.y, muzzle.z, 0, v.x, v.y, v.z, 1.0);
		}
		level.sendParticles(ParticleTypes.SMOKE, muzzle.x + look.x * 3, muzzle.y + look.y * 3, muzzle.z + look.z * 3, 2, 0.3, 0.3, 0.3, 0.01);
		DamageSource source = new DamageSource(
			level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(BULLET), player, player);
		AABB area = player.getBoundingBox().expandTowards(look.scale(range)).inflate(1.5);
		for (Entity e : level.getEntities(player, area, e -> e instanceof LivingEntity && e.isAlive())) {
			Vec3 to = e.getBoundingBox().getCenter().subtract(eye);
			double dist = to.length();
			if (dist > range || to.normalize().dot(look) < 0.9) {
				continue;
			}
			BlockHitResult wall = level.clip(new ClipContext(eye, e.getBoundingBox().getCenter(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
			if (wall.getType() == HitResult.Type.BLOCK) {
				continue;
			}
			e.invulnerableTime = 0;
			e.hurt(source, stats.damage);
			e.igniteForSeconds(5.0F);
		}
		// De vez en cuando prende la hierba o el suelo delante.
		if (random.nextFloat() < 0.06F && level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
			BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(look.scale(range)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
			if (hit.getType() == HitResult.Type.BLOCK) {
				BlockPos pos = hit.getBlockPos().relative(hit.getDirection());
				if (level.isEmptyBlock(pos) && BaseFireBlock.canBePlacedAt(level, pos, Direction.UP)) {
					level.setBlockAndUpdate(pos, BaseFireBlock.getState(level, pos));
				}
			}
		}
	}

	private static Vec3 applySpread(float pitch, float yaw, float spread, RandomSource random) {
		if (spread <= 0) {
			return Vec3.directionFromRotation(pitch, yaw);
		}
		float r = spread * (float) Math.sqrt(random.nextFloat());
		float theta = random.nextFloat() * Mth.TWO_PI;
		return Vec3.directionFromRotation(pitch + r * Mth.sin(theta), yaw + r * Mth.cos(theta));
	}

	/** Daño completo hasta la mitad del alcance, luego baja hasta el 50 %. */
	private static float falloff(double dist, double range) {
		double half = range / 2.0;
		if (dist <= half) {
			return 1.0F;
		}
		return (float) Mth.clampedLerp(1.0, 0.5, (dist - half) / half);
	}

	private static void impactBlock(ServerLevel level, BlockHitResult hit, boolean heavy) {
		BlockPos pos = hit.getBlockPos();
		BlockState state = level.getBlockState(pos);
		Vec3 loc = hit.getLocation();
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), loc.x, loc.y, loc.z, heavy ? 20 : 8, 0.05, 0.05, 0.05, 0.1);
		level.sendParticles(ParticleTypes.SMOKE, loc.x, loc.y, loc.z, heavy ? 4 : 1, 0.02, 0.02, 0.02, 0.01);
		// El cristal se rompe con los disparos.
		if (state.getSoundType() == SoundType.GLASS && state.getDestroySpeed(level, pos) >= 0) {
			level.destroyBlock(pos, false);
		}
	}

	private static void tracer(ServerLevel level, Vec3 from, Vec3 to) {
		Vec3 delta = to.subtract(from);
		double length = delta.length();
		int steps = (int) Math.min(40, length / 1.5);
		for (int s = 1; s <= steps; s++) {
			Vec3 p = from.add(delta.scale(s / (double) (steps + 1)));
			level.sendParticles(TRACER, p.x, p.y, p.z, 1, 0, 0, 0, 0);
		}
	}

	/** El ruido de cada disparo atrae a los zombis del radio, aunque no te vean. */
	private static void alertZombies(ServerLevel level, ServerPlayer player, double radius) {
		AABB area = player.getBoundingBox().inflate(radius);
		boolean canTarget = !player.isCreative() && !player.isSpectator();
		for (Zombie zombie : level.getEntitiesOfClass(Zombie.class, area,
			z -> z.isAlive() && z.getTarget() == null && z.distanceToSqr(player) <= radius * radius)) {
			if (canTarget) {
				zombie.setTarget(player);
			} else {
				zombie.getNavigation().moveTo(player.getX(), player.getY(), player.getZ(), 1.0);
			}
		}
	}

	/** Atrae a los zombis hacia un punto (explosiones, bengalas). */
	public static void alertZombiesTo(ServerLevel level, Vec3 pos, double radius) {
		AABB area = new AABB(pos, pos).inflate(radius);
		for (Zombie zombie : level.getEntitiesOfClass(Zombie.class, area,
			z -> z.isAlive() && z.getTarget() == null && z.distanceToSqr(pos) <= radius * radius)) {
			zombie.getNavigation().moveTo(pos.x, pos.y, pos.z, 1.0);
		}
	}

	// ------------------------------------------------------------------ recarga

	public static void startReload(ServerPlayer player) {
		ItemStack stack = player.getMainHandItem();
		if (!(stack.getItem() instanceof GunItem gun)) {
			return;
		}
		GunType type = gun.type();
		GunStats stats = GunStats.of(stack, player);
		UUID id = player.getUUID();
		if (RELOADS.containsKey(id) || MAINTAIN.containsKey(id) || player.getCooldowns().isOnCooldown(gun)) {
			return;
		}
		if (GunItem.jammed(stack)) {
			// Despejar: tirón del cerrojo y fuera el cartucho atascado.
			stack.remove(ModComponents.JAMMED);
			player.getCooldowns().addCooldown(gun, 16);
			ServerLevel lvl = player.serverLevel();
			lvl.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.BOLT_CYCLE, SoundSource.PLAYERS, 1.0F, 0.85F);
			player.displayClientMessage(Component.literal("Arma despejada"), true);
			int left = GunItem.loadedAmmo(stack);
			if (left > 0 && type.projectile() == GunType.Projectile.BULLET) {
				stack.set(ModComponents.LOADED_AMMO, left - 1);
			}
			return;
		}
		if (type.isDrawn() && type.projectile() == GunType.Projectile.ARROW) {
			return;
		}
		int loaded = GunItem.loadedAmmo(stack);
		if (loaded >= stats.magazine) {
			return;
		}
		int reserve = player.getAbilities().instabuild ? Integer.MAX_VALUE : countAmmo(player, type.ammo());
		if (reserve <= 0) {
			player.playNotifySound(ModSounds.DRY_FIRE, SoundSource.PLAYERS, 0.8F, 0.8F);
			player.displayClientMessage(Component.literal("No tienes ")
				.append(Component.translatable(type.ammo().getDescriptionId())), true);
			return;
		}
		ServerLevel level = player.serverLevel();
		long now = level.getGameTime();
		int total;
		if (type.reloadPerShell()) {
			int shells = Math.min(stats.magazine - loaded, reserve);
			total = shells * stats.reloadTicks + 6;
		} else {
			total = stats.reloadTicks;
			SoundEvent start = switch (type.reloadKind()) {
				case BREAK, SINGLE -> ModSounds.BREAK_OPEN;
				case REVOLVER -> ModSounds.CYLINDER_OPEN;
				default -> ModSounds.MAG_OUT;
			};
			level.playSound(null, player.getX(), player.getY(), player.getZ(), start, SoundSource.PLAYERS, 0.9F, 1.0F);
		}
		player.getCooldowns().addCooldown(gun, total);
		RELOADS.put(id, new ReloadTask(player.getInventory().selected, gun, now + stats.reloadTicks));
	}

	private static void cancelReload(ServerPlayer player) {
		ReloadTask task = RELOADS.remove(player.getUUID());
		if (task != null) {
			player.getCooldowns().removeCooldown(task.gun);
		}
	}

	// ------------------------------------------------------------------ mantenimiento

	/** Busca un kit de mantenimiento en el inventario. */
	private static ItemStack findKit(ServerPlayer player) {
		for (ItemStack s : player.getInventory().items) {
			if (s.is(ModGuns.CLEANING_KIT)) return s;
		}
		for (ItemStack s : player.getInventory().offhand) {
			if (s.is(ModGuns.CLEANING_KIT)) return s;
		}
		return ItemStack.EMPTY;
	}

	public static void startMaintain(ServerPlayer player) {
		ItemStack stack = player.getMainHandItem();
		if (!(stack.getItem() instanceof GunItem gun)) {
			return;
		}
		UUID id = player.getUUID();
		if (MAINTAIN.containsKey(id) || RELOADS.containsKey(id) || player.getCooldowns().isOnCooldown(gun)) {
			return;
		}
		if (GunItem.condition(stack) >= 1.0F && !GunItem.jammed(stack)) {
			player.displayClientMessage(Component.literal("El arma está impecable"), true);
			return;
		}
		if (findKit(player).isEmpty() && !player.getAbilities().instabuild) {
			player.displayClientMessage(Component.literal("Necesitas un kit de mantenimiento (cuerda, papel, pepita de hierro y carbón)"), true);
			return;
		}
		ServerLevel level = player.serverLevel();
		player.getCooldowns().addCooldown(gun, MAINTAIN_TICKS);
		MAINTAIN.put(id, new ReloadTask(player.getInventory().selected, gun, level.getGameTime() + MAINTAIN_TICKS));
		level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.CLEAN, SoundSource.PLAYERS, 0.9F, 1.0F);
		player.displayClientMessage(Component.literal("Desmontando y limpiando el arma..."), true);
	}

	private static void tickMaintain(MinecraftServer server) {
		Iterator<Map.Entry<UUID, ReloadTask>> it = MAINTAIN.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<UUID, ReloadTask> entry = it.next();
			ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
			ReloadTask task = entry.getValue();
			if (player == null) {
				it.remove();
				continue;
			}
			ItemStack stack = player.getMainHandItem();
			if (player.getInventory().selected != task.slot || stack.getItem() != task.gun || !player.isAlive()) {
				player.getCooldowns().removeCooldown(task.gun);
				player.displayClientMessage(Component.literal("Mantenimiento interrumpido"), true);
				it.remove();
				continue;
			}
			ServerLevel level = player.serverLevel();
			long left = task.nextTime - level.getGameTime();
			if (left == 40 || left == 20) {
				level.playSound(null, player.getX(), player.getY(), player.getZ(), left == 40 ? ModSounds.MAG_OUT : ModSounds.CLEAN, SoundSource.PLAYERS, 0.7F, 1.1F);
			}
			if (left > 0) {
				continue;
			}
			ItemStack kit = findKit(player);
			if (!kit.isEmpty() && !player.getAbilities().instabuild) {
				kit.setDamageValue(kit.getDamageValue() + 1);
				if (kit.getDamageValue() >= kit.getMaxDamage()) {
					kit.shrink(1);
					player.playNotifySound(SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, 0.8F, 1.0F);
				}
			}
			GunItem.setCondition(stack, GunItem.condition(stack) + 0.35F);
			stack.remove(ModComponents.JAMMED);
			level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.BOLT_CYCLE, SoundSource.PLAYERS, 0.9F, 1.0F);
			player.displayClientMessage(Component.literal("Mantenimiento hecho · estado " + Math.round(GunItem.condition(stack) * 100) + " %"), true);
			it.remove();
		}
	}

	public static void toggleLaser(ServerPlayer player) {
		ItemStack stack = player.getMainHandItem();
		if (!(stack.getItem() instanceof GunItem) || GunStats.of(stack).laser == 0) {
			return;
		}
		stack.set(ModComponents.LASER_ON, !laserOn(stack));
		player.playNotifySound(ModSounds.FIRE_MODE, SoundSource.PLAYERS, 0.5F, 1.6F);
	}

	public static boolean laserOn(ItemStack stack) {
		return stack.getOrDefault(ModComponents.LASER_ON, Boolean.TRUE);
	}

	public static void toggleFireMode(ServerPlayer player) {
		ItemStack stack = player.getMainHandItem();
		if (!(stack.getItem() instanceof GunItem gun) || Integer.bitCount(gun.type().modes()) < 2) {
			return;
		}
		int[] order = {GunType.SEMI, GunType.BURST, GunType.AUTO};
		int current = gun.fireMode(stack);
		int idx = 0;
		for (int i = 0; i < order.length; i++) {
			if (order[i] == current) idx = i;
		}
		int next = current;
		for (int k = 1; k <= order.length; k++) {
			int m = order[(idx + k) % order.length];
			if (gun.type().hasMode(m)) {
				next = m;
				break;
			}
		}
		stack.set(ModComponents.FIRE_MODE, next);
		player.playNotifySound(ModSounds.FIRE_MODE, SoundSource.PLAYERS, 0.8F, 1.0F);
		player.displayClientMessage(Component.literal("Modo: " + GunItem.modeName(gun.type(), next)), true);
	}

	private static int countAmmo(ServerPlayer player, Item ammo) {
		int count = 0;
		for (ItemStack s : player.getInventory().items) {
			if (s.is(ammo)) count += s.getCount();
		}
		for (ItemStack s : player.getInventory().offhand) {
			if (s.is(ammo)) count += s.getCount();
		}
		return count;
	}

	private static int takeAmmo(ServerPlayer player, Item ammo, int wanted) {
		if (player.getAbilities().instabuild) {
			return wanted;
		}
		int taken = 0;
		List<ItemStack> all = new ArrayList<>(player.getInventory().items);
		all.addAll(player.getInventory().offhand);
		for (ItemStack s : all) {
			if (taken >= wanted) break;
			if (s.is(ammo)) {
				int n = Math.min(wanted - taken, s.getCount());
				s.shrink(n);
				taken += n;
			}
		}
		return taken;
	}

	// ------------------------------------------------------------------ tick

	private static void tick(MinecraftServer server) {
		tickMaintain(server);
		BLOOM.replaceAll((k, v) -> v * 0.82F);
		BLOOM.values().removeIf(v -> v < 0.01F);

		Iterator<Map.Entry<UUID, ReloadTask>> it = RELOADS.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<UUID, ReloadTask> entry = it.next();
			ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
			ReloadTask task = entry.getValue();
			if (player == null) {
				it.remove();
				continue;
			}
			ItemStack stack = player.getMainHandItem();
			// Si cambias de arma a mitad de recarga, se cancela.
			if (player.getInventory().selected != task.slot || stack.getItem() != task.gun || !player.isAlive()) {
				player.getCooldowns().removeCooldown(task.gun);
				it.remove();
				continue;
			}
			ServerLevel level = player.serverLevel();
			long now = level.getGameTime();
			if (now < task.nextTime) {
				continue;
			}
			GunType type = task.gun.type();
			GunStats stats = GunStats.of(stack, player);
			int loaded = GunItem.loadedAmmo(stack);
			if (type.reloadPerShell()) {
				if (takeAmmo(player, type.ammo(), 1) == 1) {
					loaded++;
					stack.set(ModComponents.LOADED_AMMO, loaded);
					level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.SHELL_INSERT, SoundSource.PLAYERS, 0.8F, 0.95F + player.getRandom().nextFloat() * 0.1F);
				}
				boolean more = loaded < stats.magazine && (player.getAbilities().instabuild || countAmmo(player, type.ammo()) > 0);
				if (more) {
					task.nextTime = now + stats.reloadTicks;
				} else {
					SoundEvent end = type.action() == GunType.Action.PUMP ? ModSounds.SHOTGUN_PUMP
						: type.action() == GunType.Action.LEVER ? ModSounds.LEVER_CYCLE : ModSounds.BOLT_CYCLE;
					level.playSound(null, player.getX(), player.getY(), player.getZ(), end, SoundSource.PLAYERS, 0.9F, 1.0F);
					player.getCooldowns().removeCooldown(task.gun);
					it.remove();
				}
			} else {
				int needed = stats.magazine - loaded;
				int perItem = type.roundsPerItem();
				int items = (needed + perItem - 1) / perItem;
				int taken = takeAmmo(player, type.ammo(), items);
				stack.set(ModComponents.LOADED_AMMO, loaded + Math.min(needed, taken * perItem));
				SoundEvent end = switch (type.reloadKind()) {
					case BREAK, SINGLE -> ModSounds.BREAK_CLOSE;
					case REVOLVER -> ModSounds.CYLINDER_CLOSE;
					default -> ModSounds.MAG_IN;
				};
				level.playSound(null, player.getX(), player.getY(), player.getZ(), end, SoundSource.PLAYERS, 0.9F, 1.0F);
				if (type.action() == GunType.Action.BOLT || type.projectile() == GunType.Projectile.BULLET && type.reloadKind() == GunType.ReloadKind.MAG && loaded == 0) {
					DELAYED.add(new DelayedSound(level, player.getUUID(), ModSounds.BOLT_CYCLE, now + 5));
				}
				it.remove();
			}
		}

		Iterator<DelayedSound> sounds = DELAYED.iterator();
		while (sounds.hasNext()) {
			DelayedSound d = sounds.next();
			if (d.level().getGameTime() >= d.time()) {
				ServerPlayer p = server.getPlayerList().getPlayer(d.player());
				if (p != null) {
					d.level().playSound(null, p.getX(), p.getY(), p.getZ(), d.sound(), SoundSource.PLAYERS, 0.9F, 1.0F);
				}
				sounds.remove();
			}
		}
	}
}
