package com.ceniza.gun;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

/**
 * Punto de extensión para que otros sistemas (p. ej. el árbol de especialidades) modifiquen las armas de un jugador.
 * Todos los métodos tienen valor neutro por defecto; se registran con {@link #register} y se combinan
 * multiplicando (los multiplicadores), con "y" lógico ({@link #canCraft}) o sumando ({@link #craftQualityBonus}).
 * Se consultan en el servidor y también en el cliente (retroceso y balanceo de la cámara), así que si dependen de
 * datos del jugador, esos datos deben estar sincronizados con el cliente.
 */
public interface PlayerGunModifiers {
	/** Retroceso vertical y lateral (cámara y bloom). */
	default float recoilMult(Player player) { return 1.0F; }

	/** Duración de la recarga (menor = más rápida). */
	default float reloadTimeMult(Player player) { return 1.0F; }

	/** Dispersión desde la cadera y apuntando. */
	default float spreadMult(Player player) { return 1.0F; }

	/** Desgaste del arma por disparo. */
	default float wearMult(Player player) { return 1.0F; }

	/** Probabilidad de encasquillarse (solo bajo el 50 % de estado). */
	default float jamChanceMult(Player player) { return 1.0F; }

	/** Balanceo de la mira al apuntar con visor. */
	default float aimSwayMult(Player player) { return 1.0F; }

	/** Si el jugador puede fabricar esa receta de estación (id = id del objeto resultado, p. ej. ceniza:dmr). */
	default boolean canCraft(Player player, ResourceLocation recipe) { return true; }

	/** Bonus de calidad al fabricar: fracción extra de unidades en recetas apilables (0,25 = +25 %). */
	default float craftQualityBonus(Player player) { return 0.0F; }

	List<PlayerGunModifiers> REGISTRY = new CopyOnWriteArrayList<>();

	static void register(PlayerGunModifiers modifiers) {
		REGISTRY.add(modifiers);
	}

	static float recoil(Player p) {
		float m = 1.0F;
		for (PlayerGunModifiers g : REGISTRY) m *= g.recoilMult(p);
		return m;
	}

	static float reloadTime(Player p) {
		float m = 1.0F;
		for (PlayerGunModifiers g : REGISTRY) m *= g.reloadTimeMult(p);
		return m;
	}

	static float spread(Player p) {
		float m = 1.0F;
		for (PlayerGunModifiers g : REGISTRY) m *= g.spreadMult(p);
		return m;
	}

	static float wear(Player p) {
		float m = 1.0F;
		for (PlayerGunModifiers g : REGISTRY) m *= g.wearMult(p);
		return m;
	}

	static float jamChance(Player p) {
		float m = 1.0F;
		for (PlayerGunModifiers g : REGISTRY) m *= g.jamChanceMult(p);
		return m;
	}

	static float aimSway(Player p) {
		float m = 1.0F;
		for (PlayerGunModifiers g : REGISTRY) m *= g.aimSwayMult(p);
		return m;
	}

	static boolean allowsCraft(Player p, ResourceLocation recipe) {
		for (PlayerGunModifiers g : REGISTRY) {
			if (!g.canCraft(p, recipe)) return false;
		}
		return true;
	}

	static float qualityBonus(Player p) {
		float b = 0.0F;
		for (PlayerGunModifiers g : REGISTRY) b += g.craftQualityBonus(p);
		return b;
	}
}
