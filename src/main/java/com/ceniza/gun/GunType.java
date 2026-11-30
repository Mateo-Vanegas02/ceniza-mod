package com.ceniza.gun;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

/**
 * Estadísticas base de un arma (sin accesorios). Todas salen del diseño "Arsenal del mod de zombis"
 * y se generan en {@link GunCatalog}. Zombi normal = 20 PV, 20 ticks por segundo.
 */
public record GunType(
	String id,
	String gunClass,
	String tier,
	String ammoId,
	int roundsPerItem,
	int magazine,
	float damage,
	int pellets,
	int rpm,
	double range,
	float recoilVertical,
	float recoilHorizontal,
	int reloadTicks,
	ReloadKind reloadKind,
	int modes,
	Action action,
	Projectile projectile,
	float hipSpread,
	float aimSpread,
	float aimZoom,
	float headshotMultiplier,
	double noiseRadius,
	int spinUpTicks,
	boolean heavy,
	boolean needsBrace,
	int slots,
	String soundFamily,
	/** Aumentos de la mira integrada (0 = no tiene). */
	int nativeScope,
	/** Velocidad de la bala en bloques/tick: con la gravedad decide la caída a distancia. */
	float velocity,
	/** Disparos que aguanta desde 100 % hasta 0 % de estado. */
	int lifeShots,
	/** Ticks para tensar del todo (arco y ballesta). 0 = arma normal. */
	int drawTicks,
	/** Distancia de puesta a cero de la mira (bloques). */
	int zeroDistance
) {
	/** Gravedad de las balas (bloques/tick²). */
	public static final float BULLET_GRAVITY = 0.06F;

	public static final int SEMI = 1, AUTO = 2, BURST = 4;
	public static final int SLOT_OPTIC = 1, SLOT_MUZZLE = 2, SLOT_UNDER = 4, SLOT_MAG = 8, SLOT_STOCK = 16, SLOT_SIDE = 32;

	public enum ReloadKind { MAG, SHELL, BREAK, SINGLE, REVOLVER }

	public enum Action { SEMI, PUMP, LEVER, BOLT, BREAK, SINGLE, REVOLVER }

	public enum Projectile { BULLET, ARROW, BOLT, GRENADE, ROCKET, FLAME, HARPOON, FLARE }

	/** Ticks mínimos entre disparos (600 disparos/min = 2 ticks). */
	public int cooldownTicks() {
		return Math.max(1, Math.round(1200.0F / rpm));
	}

	/** Balas por tick en armas que superan 1200 disparos/min (la rotativa). */
	public int shotsPerTick() {
		return Math.max(1, rpm / 1200);
	}

	public boolean reloadPerShell() {
		return reloadKind == ReloadKind.SHELL;
	}

	public boolean hasMode(int mode) {
		return (modes & mode) != 0;
	}

	public int defaultMode() {
		return hasMode(AUTO) ? AUTO : hasMode(SEMI) ? SEMI : BURST;
	}

	public boolean hasSlot(int slot) {
		return (slots & slot) != 0;
	}

	public Item ammo() {
		return BuiltInRegistries.ITEM.get(ResourceLocation.parse(ammoId));
	}

	public boolean isDrawn() {
		return drawTicks > 0;
	}

	public boolean isHitscan() {
		return projectile == Projectile.BULLET;
	}
}
