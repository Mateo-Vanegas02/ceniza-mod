package com.ceniza.skill;

import com.ceniza.gun.GunCatalog;
import com.ceniza.gun.GunType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Qué recetas de las mesas exigen nivel de especialidad. Las armas improvisadas y civiles son libres;
 * las militares piden Balística 3 y las especiales Balística 8 o más. Explosivos e Ingeniería abren
 * los lanzadores, la munición pesada, las piezas pesadas y los accesorios avanzados.
 * En creativo no se limita nada.
 */
public final class RecipeGates {
	public record Gate(Branch branch, int level) {
	}

	private static final Map<ResourceLocation, Gate> GATES = new LinkedHashMap<>();

	static {
		for (GunType g : GunCatalog.GUNS) {
			if ("mil".equals(g.tier())) put(g.id(), Branch.BALLISTICS, 3);
			else if ("esp".equals(g.tier())) put(g.id(), Branch.BALLISTICS, 8);
		}
		// armas concretas
		put("precision_338", Branch.BALLISTICS, 5);
		put("antimateriel_50", Branch.BALLISTICS, 7);
		put("heavy_pistol_50", Branch.BALLISTICS, 4);
		put("gpmg_762", Branch.BALLISTICS, 5);
		put("hmg_50", Branch.BALLISTICS, 8);
		put("minigun", Branch.BALLISTICS, 9);
		put("grenade_launcher", Branch.EXPLOSIVES, 3);
		put("drum_grenade_launcher", Branch.EXPLOSIVES, 5);
		put("rocket_launcher", Branch.EXPLOSIVES, 6);
		put("flamethrower", Branch.EXPLOSIVES, 6);
		// munición
		for (String a : new String[]{"ammo_556", "ammo_545", "ammo_762", "ammo_3030", "ammo_762x51", "refined_powder"}) {
			put(a, Branch.BALLISTICS, 2);
		}
		put("ammo_50ae", Branch.BALLISTICS, 3);
		put("ammo_338", Branch.BALLISTICS, 5);
		put("ammo_50bmg", Branch.BALLISTICS, 7);
		put("grenade_40mm", Branch.EXPLOSIVES, 2);
		put("rocket", Branch.EXPLOSIVES, 4);
		put("fuel_canister", Branch.EXPLOSIVES, 4);
		// piezas del torno
		put("fire_selector", Branch.ENGINEERING, 2);
		put("heavy_receiver", Branch.ENGINEERING, 4);
		put("heavy_barrel", Branch.ENGINEERING, 4);
		// accesorios
		put("suppressor", Branch.BALLISTICS, 3);
		put("scope_8x", Branch.BALLISTICS, 4);
		put("acog_4x", Branch.ENGINEERING, 3);
		put("drum_mag", Branch.ENGINEERING, 3);
		put("nv_scope", Branch.ENGINEERING, 5);
		put("peq_ir", Branch.ENGINEERING, 6);
		put("thermal_scope", Branch.ENGINEERING, 7);
	}

	private RecipeGates() {
	}

	private static void put(String id, Branch branch, int level) {
		GATES.put(ResourceLocation.fromNamespaceAndPath("ceniza", id), new Gate(branch, level));
	}

	/** Requisito de una receta (null = libre). */
	public static Gate gate(ResourceLocation result) {
		return GATES.get(result);
	}

	public static boolean canCraft(Player player, ResourceLocation result) {
		Gate g = GATES.get(result);
		if (g == null || player.getAbilities().instabuild) return true;
		return SkillSystem.get(player).level(g.branch()) >= g.level();
	}

	/** Recetas que se abren justo al llegar a ese nivel de esa rama. */
	public static List<ResourceLocation> unlockedAt(Branch branch, int level) {
		List<ResourceLocation> out = new ArrayList<>();
		for (Map.Entry<ResourceLocation, Gate> e : GATES.entrySet()) {
			if (e.getValue().branch() == branch && e.getValue().level() == level) out.add(e.getKey());
		}
		return out;
	}

	public static Map<ResourceLocation, Gate> all() {
		return Collections.unmodifiableMap(GATES);
	}
}
