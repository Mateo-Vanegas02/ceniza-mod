package com.ceniza.station;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Recetas de las tres mesas. ARCHIVO GENERADO por gen2/emit_java.py. */
public final class StationRecipes {
	private static final Map<Station, List<StationRecipe>> BY_STATION = new EnumMap<>(Station.class);

	static {
		for (Station s : Station.values()) {
			BY_STATION.put(s, new ArrayList<>());
		}
		r(Station.LATHE, "ceniza:casing", 8, i("minecraft:copper_ingot", 1), i("minecraft:coal", 1));
		r(Station.LATHE, "ceniza:pistol_frame", 1, i("minecraft:iron_ingot", 3), i("minecraft:coal", 1));
		r(Station.LATHE, "ceniza:revolver_frame", 1, i("minecraft:iron_ingot", 4), i("minecraft:coal", 1));
		r(Station.LATHE, "ceniza:smg_receiver", 1, i("minecraft:iron_ingot", 4), i("minecraft:coal", 2));
		r(Station.LATHE, "ceniza:shotgun_receiver", 1, i("minecraft:iron_ingot", 4), i("minecraft:coal", 2));
		r(Station.LATHE, "ceniza:rifle_receiver", 1, i("minecraft:iron_ingot", 5), i("minecraft:coal", 2));
		r(Station.LATHE, "ceniza:heavy_receiver", 1, i("minecraft:iron_ingot", 8), i("minecraft:coal", 3));
		r(Station.LATHE, "ceniza:short_barrel", 1, i("minecraft:iron_ingot", 2), i("minecraft:coal", 1));
		r(Station.LATHE, "ceniza:medium_barrel", 1, i("minecraft:iron_ingot", 3), i("minecraft:coal", 1));
		r(Station.LATHE, "ceniza:long_barrel", 1, i("minecraft:iron_ingot", 4), i("minecraft:coal", 2));
		r(Station.LATHE, "ceniza:shotgun_barrel", 1, i("minecraft:iron_ingot", 3), i("minecraft:coal", 1));
		r(Station.LATHE, "ceniza:heavy_barrel", 1, i("minecraft:iron_ingot", 6), i("minecraft:coal", 2));
		r(Station.LATHE, "ceniza:bolt", 1, i("minecraft:iron_ingot", 2), i("minecraft:coal", 1));
		r(Station.LATHE, "ceniza:slide", 1, i("minecraft:iron_ingot", 2), i("minecraft:coal", 1));
		r(Station.LATHE, "ceniza:spring", 2, i("minecraft:iron_ingot", 1), i("minecraft:coal", 1));
		r(Station.LATHE, "ceniza:cylinder", 1, i("minecraft:iron_ingot", 3), i("minecraft:coal", 1));
		r(Station.LATHE, "ceniza:firing_mechanism", 1, i("minecraft:iron_ingot", 1), i("minecraft:redstone", 1), i("minecraft:coal", 1));
		r(Station.LATHE, "ceniza:fire_selector", 1, i("minecraft:iron_ingot", 1), i("minecraft:redstone", 2), i("minecraft:gold_nugget", 2), i("minecraft:coal", 1));
		r(Station.LATHE, "ceniza:magazine", 2, i("minecraft:iron_ingot", 2), i("minecraft:coal", 1));
		r(Station.LATHE, "ceniza:iron_pipe", 2, i("minecraft:iron_ingot", 1), i("minecraft:coal", 1));
		r(Station.LATHE, "ceniza:harpoon", 2, i("minecraft:iron_ingot", 1), i("minecraft:coal", 1));
		r(Station.RELOADING_PRESS, "ceniza:primer", 4, i("minecraft:iron_nugget", 1), i("minecraft:redstone", 1));
		r(Station.RELOADING_PRESS, "ceniza:refined_powder", 2, i("minecraft:gunpowder", 2), i("minecraft:coal", 1));
		r(Station.RELOADING_PRESS, "ceniza:ammo_22lr", 16, i("ceniza:casing", 1), i("ceniza:primer", 1), i("minecraft:gunpowder", 1), i("minecraft:iron_nugget", 1));
		r(Station.RELOADING_PRESS, "ceniza:ammo_9mm", 12, i("ceniza:casing", 1), i("ceniza:primer", 1), i("minecraft:gunpowder", 1), i("minecraft:iron_nugget", 1));
		r(Station.RELOADING_PRESS, "ceniza:ammo_45acp", 10, i("ceniza:casing", 1), i("ceniza:primer", 1), i("minecraft:gunpowder", 2), i("minecraft:iron_nugget", 1));
		r(Station.RELOADING_PRESS, "ceniza:ammo_57", 12, i("ceniza:casing", 1), i("ceniza:primer", 1), i("minecraft:gunpowder", 1), i("minecraft:iron_nugget", 1), i("minecraft:coal", 1));
		r(Station.RELOADING_PRESS, "ceniza:ammo_357", 8, i("ceniza:casing", 1), i("ceniza:primer", 1), i("minecraft:gunpowder", 2), i("minecraft:iron_nugget", 1));
		r(Station.RELOADING_PRESS, "ceniza:ammo_44", 6, i("ceniza:casing", 1), i("ceniza:primer", 1), i("minecraft:gunpowder", 2), i("minecraft:iron_nugget", 2));
		r(Station.RELOADING_PRESS, "ceniza:ammo_50ae", 6, i("ceniza:casing", 2), i("ceniza:primer", 1), i("minecraft:gunpowder", 2), i("minecraft:iron_nugget", 2));
		r(Station.RELOADING_PRESS, "ceniza:ammo_556", 10, i("ceniza:casing", 1), i("ceniza:primer", 1), i("ceniza:refined_powder", 1), i("minecraft:iron_nugget", 1));
		r(Station.RELOADING_PRESS, "ceniza:ammo_545", 10, i("ceniza:casing", 1), i("ceniza:primer", 1), i("ceniza:refined_powder", 1), i("minecraft:iron_nugget", 1));
		r(Station.RELOADING_PRESS, "ceniza:ammo_762", 8, i("ceniza:casing", 1), i("ceniza:primer", 1), i("ceniza:refined_powder", 1), i("minecraft:iron_nugget", 1));
		r(Station.RELOADING_PRESS, "ceniza:ammo_3030", 6, i("ceniza:casing", 1), i("ceniza:primer", 1), i("ceniza:refined_powder", 1), i("minecraft:iron_nugget", 2));
		r(Station.RELOADING_PRESS, "ceniza:ammo_762x51", 6, i("ceniza:casing", 1), i("ceniza:primer", 1), i("ceniza:refined_powder", 2), i("minecraft:iron_nugget", 2));
		r(Station.RELOADING_PRESS, "ceniza:ammo_338", 4, i("ceniza:casing", 2), i("ceniza:primer", 1), i("ceniza:refined_powder", 2), i("minecraft:iron_ingot", 1));
		r(Station.RELOADING_PRESS, "ceniza:ammo_50bmg", 4, i("ceniza:casing", 3), i("ceniza:primer", 1), i("ceniza:refined_powder", 3), i("minecraft:iron_ingot", 1));
		r(Station.RELOADING_PRESS, "ceniza:shell_12ga", 6, i("ceniza:casing", 1), i("minecraft:paper", 1), i("ceniza:primer", 1), i("minecraft:gunpowder", 1), i("minecraft:iron_nugget", 3));
		r(Station.RELOADING_PRESS, "ceniza:grenade_40mm", 2, i("ceniza:casing", 2), i("ceniza:primer", 1), i("minecraft:tnt", 1), i("minecraft:iron_nugget", 2));
		r(Station.RELOADING_PRESS, "ceniza:rocket", 1, i("minecraft:iron_ingot", 1), i("minecraft:tnt", 2), i("minecraft:gunpowder", 2), i("minecraft:firework_rocket", 1));
		r(Station.RELOADING_PRESS, "ceniza:fuel_canister", 1, i("minecraft:coal", 4), i("minecraft:iron_ingot", 1));
		r(Station.RELOADING_PRESS, "ceniza:flare", 2, i("minecraft:paper", 1), i("minecraft:gunpowder", 1), i("minecraft:glowstone_dust", 1));
		r(Station.GUNSMITH_BENCH, "ceniza:sport_pistol_22", 1, i("ceniza:pistol_frame", 1), i("ceniza:short_barrel", 1), i("ceniza:firing_mechanism", 1), i("ceniza:slide", 1), i("ceniza:spring", 1), i("ceniza:magazine", 1));
		r(Station.GUNSMITH_BENCH, "ceniza:compact_pistol", 1, i("ceniza:pistol_frame", 1), i("ceniza:short_barrel", 1), i("ceniza:firing_mechanism", 1), i("ceniza:slide", 1), i("ceniza:spring", 1), i("ceniza:magazine", 1));
		r(Station.GUNSMITH_BENCH, "ceniza:service_pistol", 1, i("ceniza:pistol_frame", 1), i("ceniza:short_barrel", 1), i("ceniza:firing_mechanism", 1), i("ceniza:slide", 1), i("ceniza:spring", 1), i("ceniza:magazine", 1));
		r(Station.GUNSMITH_BENCH, "ceniza:steel_pistol_45", 1, i("ceniza:pistol_frame", 1), i("ceniza:short_barrel", 1), i("ceniza:firing_mechanism", 1), i("ceniza:slide", 1), i("ceniza:spring", 1), i("ceniza:magazine", 1));
		r(Station.GUNSMITH_BENCH, "ceniza:revolver_357", 1, i("ceniza:revolver_frame", 1), i("ceniza:short_barrel", 1), i("ceniza:firing_mechanism", 1), i("ceniza:cylinder", 1));
		r(Station.GUNSMITH_BENCH, "ceniza:revolver_44", 1, i("ceniza:revolver_frame", 1), i("ceniza:short_barrel", 1), i("ceniza:firing_mechanism", 1), i("ceniza:cylinder", 1));
		r(Station.GUNSMITH_BENCH, "ceniza:heavy_pistol_50", 1, i("ceniza:pistol_frame", 1), i("ceniza:short_barrel", 1), i("ceniza:firing_mechanism", 1), i("ceniza:slide", 1), i("ceniza:spring", 1), i("ceniza:magazine", 1), i("minecraft:iron_ingot", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:machine_pistol", 1, i("ceniza:smg_receiver", 1), i("ceniza:short_barrel", 1), i("ceniza:fire_selector", 1), i("ceniza:bolt", 1), i("ceniza:spring", 1), i("ceniza:polymer_stock", 1), i("ceniza:magazine", 2), i("minecraft:iron_ingot", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:flare_gun", 1, i("ceniza:iron_pipe", 1), i("ceniza:simple_mechanism", 1), i("minecraft:orange_dye", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:smg_9mm", 1, i("ceniza:smg_receiver", 1), i("ceniza:short_barrel", 1), i("ceniza:fire_selector", 1), i("ceniza:bolt", 1), i("ceniza:spring", 1), i("ceniza:polymer_stock", 1), i("ceniza:magazine", 2), i("minecraft:iron_ingot", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:compact_smg", 1, i("ceniza:smg_receiver", 1), i("ceniza:short_barrel", 1), i("ceniza:fire_selector", 1), i("ceniza:bolt", 1), i("ceniza:spring", 1), i("ceniza:polymer_stock", 1), i("ceniza:magazine", 2), i("minecraft:iron_ingot", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:drum_smg_45", 1, i("ceniza:smg_receiver", 1), i("ceniza:short_barrel", 1), i("ceniza:fire_selector", 1), i("ceniza:bolt", 1), i("ceniza:spring", 1), i("ceniza:wood_stock", 1), i("ceniza:magazine", 3), i("minecraft:iron_ingot", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:pdw_57", 1, i("ceniza:smg_receiver", 1), i("ceniza:short_barrel", 1), i("ceniza:fire_selector", 1), i("ceniza:bolt", 1), i("ceniza:spring", 1), i("ceniza:polymer_stock", 1), i("ceniza:magazine", 2), i("minecraft:iron_ingot", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:sawed_off", 1, i("ceniza:shotgun_receiver", 1), i("ceniza:shotgun_barrel", 2), i("ceniza:firing_mechanism", 1));
		r(Station.GUNSMITH_BENCH, "ceniza:double_barrel", 1, i("ceniza:shotgun_receiver", 1), i("ceniza:shotgun_barrel", 2), i("ceniza:firing_mechanism", 1), i("ceniza:wood_stock", 1));
		r(Station.GUNSMITH_BENCH, "ceniza:pump_shotgun", 1, i("ceniza:shotgun_receiver", 1), i("ceniza:shotgun_barrel", 1), i("ceniza:firing_mechanism", 1), i("ceniza:wood_stock", 1));
		r(Station.GUNSMITH_BENCH, "ceniza:semi_shotgun", 1, i("ceniza:shotgun_receiver", 1), i("ceniza:shotgun_barrel", 1), i("ceniza:firing_mechanism", 1), i("ceniza:bolt", 1), i("ceniza:spring", 1), i("ceniza:polymer_stock", 1), i("minecraft:iron_ingot", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:lever_shotgun", 1, i("ceniza:shotgun_receiver", 1), i("ceniza:shotgun_barrel", 1), i("ceniza:firing_mechanism", 1), i("ceniza:wood_stock", 1));
		r(Station.GUNSMITH_BENCH, "ceniza:drum_shotgun", 1, i("ceniza:shotgun_receiver", 1), i("ceniza:shotgun_barrel", 1), i("ceniza:fire_selector", 1), i("ceniza:bolt", 1), i("ceniza:spring", 2), i("ceniza:polymer_stock", 1), i("ceniza:magazine", 3), i("minecraft:iron_ingot", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:assault_rifle", 1, i("ceniza:rifle_receiver", 1), i("ceniza:medium_barrel", 1), i("ceniza:fire_selector", 1), i("ceniza:bolt", 1), i("ceniza:spring", 1), i("ceniza:polymer_stock", 1), i("ceniza:handguard", 1), i("ceniza:magazine", 2), i("minecraft:iron_ingot", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:carbine_556", 1, i("ceniza:rifle_receiver", 1), i("ceniza:medium_barrel", 1), i("ceniza:fire_selector", 1), i("ceniza:bolt", 1), i("ceniza:spring", 1), i("ceniza:polymer_stock", 1), i("ceniza:handguard", 1), i("ceniza:magazine", 2), i("minecraft:iron_ingot", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:bullpup_556", 1, i("ceniza:rifle_receiver", 1), i("ceniza:medium_barrel", 1), i("ceniza:fire_selector", 1), i("ceniza:bolt", 1), i("ceniza:spring", 1), i("ceniza:polymer_stock", 1), i("ceniza:handguard", 1), i("ceniza:magazine", 2), i("minecraft:iron_ingot", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:rifle_545", 1, i("ceniza:rifle_receiver", 1), i("ceniza:medium_barrel", 1), i("ceniza:fire_selector", 1), i("ceniza:bolt", 1), i("ceniza:spring", 1), i("ceniza:polymer_stock", 1), i("ceniza:handguard", 1), i("ceniza:magazine", 2), i("minecraft:iron_ingot", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:battle_rifle", 1, i("ceniza:rifle_receiver", 1), i("ceniza:medium_barrel", 1), i("ceniza:fire_selector", 1), i("ceniza:bolt", 1), i("ceniza:spring", 1), i("ceniza:polymer_stock", 1), i("ceniza:handguard", 1), i("ceniza:magazine", 1), i("minecraft:iron_ingot", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:lever_22", 1, i("ceniza:rifle_receiver", 1), i("ceniza:long_barrel", 1), i("ceniza:firing_mechanism", 1), i("ceniza:bolt", 1), i("ceniza:wood_stock", 1));
		r(Station.GUNSMITH_BENCH, "ceniza:lever_3030", 1, i("ceniza:rifle_receiver", 1), i("ceniza:long_barrel", 1), i("ceniza:firing_mechanism", 1), i("ceniza:bolt", 1), i("ceniza:wood_stock", 1));
		r(Station.GUNSMITH_BENCH, "ceniza:semi_carbine", 1, i("ceniza:rifle_receiver", 1), i("ceniza:long_barrel", 1), i("ceniza:firing_mechanism", 1), i("ceniza:bolt", 1), i("ceniza:wood_stock", 1));
		r(Station.GUNSMITH_BENCH, "ceniza:dmr", 1, i("ceniza:rifle_receiver", 1), i("ceniza:long_barrel", 1), i("ceniza:firing_mechanism", 1), i("ceniza:bolt", 1), i("ceniza:polymer_stock", 1), i("ceniza:scope_4x", 1), i("minecraft:iron_ingot", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:hunting_rifle", 1, i("ceniza:rifle_receiver", 1), i("ceniza:long_barrel", 1), i("ceniza:firing_mechanism", 1), i("ceniza:bolt", 1), i("ceniza:polymer_stock", 1), i("ceniza:scope_4x", 1));
		r(Station.GUNSMITH_BENCH, "ceniza:precision_338", 1, i("ceniza:rifle_receiver", 1), i("ceniza:long_barrel", 2), i("ceniza:firing_mechanism", 1), i("ceniza:bolt", 1), i("ceniza:polymer_stock", 1), i("ceniza:scope_4x", 1), i("minecraft:iron_ingot", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:antimateriel_50", 1, i("ceniza:heavy_receiver", 1), i("ceniza:heavy_barrel", 1), i("ceniza:firing_mechanism", 1), i("ceniza:bolt", 1), i("ceniza:spring", 1), i("ceniza:polymer_stock", 1), i("ceniza:scope_4x", 1), i("ceniza:bipod", 1), i("minecraft:iron_ingot", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:lmg_556", 1, i("ceniza:rifle_receiver", 1), i("ceniza:heavy_barrel", 1), i("ceniza:fire_selector", 1), i("ceniza:bolt", 1), i("ceniza:spring", 1), i("ceniza:polymer_stock", 1), i("ceniza:bipod", 1), i("ceniza:ammo_box", 1), i("minecraft:iron_ingot", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:gpmg_762", 1, i("ceniza:heavy_receiver", 1), i("ceniza:heavy_barrel", 1), i("ceniza:fire_selector", 1), i("ceniza:bolt", 1), i("ceniza:spring", 1), i("ceniza:bipod", 1), i("ceniza:ammo_box", 1), i("minecraft:iron_ingot", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:hmg_50", 1, i("ceniza:heavy_receiver", 1), i("ceniza:heavy_barrel", 2), i("ceniza:fire_selector", 1), i("ceniza:bolt", 1), i("ceniza:spring", 2), i("ceniza:ammo_box", 1), i("minecraft:iron_block", 1), i("minecraft:redstone", 4));
		r(Station.GUNSMITH_BENCH, "ceniza:minigun", 1, i("ceniza:heavy_receiver", 1), i("ceniza:heavy_barrel", 6), i("ceniza:fire_selector", 1), i("ceniza:ammo_box", 2), i("minecraft:redstone_block", 1), i("minecraft:iron_block", 1), i("minecraft:redstone", 4));
		r(Station.GUNSMITH_BENCH, "ceniza:grenade_launcher", 1, i("ceniza:shotgun_receiver", 1), i("ceniza:heavy_barrel", 1), i("ceniza:firing_mechanism", 1), i("ceniza:wood_stock", 1), i("minecraft:iron_ingot", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:drum_grenade_launcher", 1, i("ceniza:revolver_frame", 1), i("ceniza:heavy_barrel", 1), i("ceniza:firing_mechanism", 1), i("ceniza:cylinder", 2), i("ceniza:polymer_stock", 1), i("minecraft:iron_ingot", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:rocket_launcher", 1, i("ceniza:heavy_barrel", 2), i("ceniza:firing_mechanism", 1), i("ceniza:scope_4x", 1), i("minecraft:iron_ingot", 4), i("minecraft:iron_ingot", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:flamethrower", 1, i("ceniza:iron_pipe", 2), i("ceniza:firing_mechanism", 1), i("minecraft:flint_and_steel", 1), i("minecraft:bucket", 2), i("minecraft:iron_ingot", 4), i("minecraft:iron_block", 1), i("minecraft:redstone", 4));
		r(Station.GUNSMITH_BENCH, "ceniza:harpoon_gun", 1, i("ceniza:iron_pipe", 2), i("ceniza:simple_mechanism", 1), i("minecraft:piston", 1));
		r(Station.GUNSMITH_BENCH, "ceniza:wood_stock", 1, i("minecraft:oak_planks", 3), i("minecraft:stick", 1));
		r(Station.GUNSMITH_BENCH, "ceniza:polymer_stock", 1, i("minecraft:iron_ingot", 1), i("minecraft:slime_ball", 1), i("minecraft:black_dye", 1));
		r(Station.GUNSMITH_BENCH, "ceniza:handguard", 1, i("minecraft:oak_planks", 2), i("minecraft:iron_nugget", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:ammo_box", 1, i("minecraft:iron_ingot", 2), i("minecraft:leather", 1));
		r(Station.GUNSMITH_BENCH, "ceniza:red_dot", 1, i("minecraft:glass_pane", 1), i("minecraft:redstone", 1), i("minecraft:iron_ingot", 1));
		r(Station.GUNSMITH_BENCH, "ceniza:holo_sight", 1, i("minecraft:glass_pane", 2), i("minecraft:glowstone_dust", 1), i("minecraft:iron_ingot", 1));
		r(Station.GUNSMITH_BENCH, "ceniza:scope_4x", 1, i("minecraft:spyglass", 1), i("minecraft:iron_ingot", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:scope_8x", 1, i("minecraft:spyglass", 2), i("minecraft:iron_ingot", 2), i("minecraft:gold_ingot", 1));
		r(Station.GUNSMITH_BENCH, "ceniza:suppressor", 1, i("ceniza:medium_barrel", 1), i("minecraft:white_wool", 2), i("minecraft:iron_ingot", 1));
		r(Station.GUNSMITH_BENCH, "ceniza:compensator", 1, i("minecraft:iron_ingot", 2), i("minecraft:iron_nugget", 3));
		r(Station.GUNSMITH_BENCH, "ceniza:flash_hider", 1, i("minecraft:iron_ingot", 2), i("minecraft:coal", 1));
		r(Station.GUNSMITH_BENCH, "ceniza:choke", 1, i("minecraft:iron_ingot", 1), i("minecraft:iron_nugget", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:vertical_grip", 1, i("minecraft:iron_ingot", 1), i("minecraft:slime_ball", 1));
		r(Station.GUNSMITH_BENCH, "ceniza:angled_grip", 1, i("minecraft:iron_ingot", 1), i("minecraft:slime_ball", 1), i("minecraft:iron_nugget", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:laser", 1, i("minecraft:redstone", 2), i("minecraft:glass_pane", 1), i("minecraft:iron_nugget", 3));
		r(Station.GUNSMITH_BENCH, "ceniza:laser_green", 1, i("minecraft:redstone", 2), i("minecraft:emerald", 1), i("minecraft:glass_pane", 1), i("minecraft:iron_nugget", 3));
		r(Station.GUNSMITH_BENCH, "ceniza:peq_ir", 1, i("minecraft:redstone", 3), i("minecraft:glowstone_dust", 2), i("minecraft:glass_pane", 1), i("minecraft:iron_ingot", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:acog_4x", 1, i("minecraft:spyglass", 1), i("minecraft:glowstone_dust", 1), i("minecraft:iron_ingot", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:nv_scope", 1, i("minecraft:spyglass", 1), i("minecraft:glowstone_dust", 4), i("minecraft:emerald", 1), i("minecraft:iron_ingot", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:thermal_scope", 1, i("minecraft:spyglass", 1), i("minecraft:magma_cream", 2), i("minecraft:redstone", 4), i("minecraft:gold_ingot", 1), i("minecraft:iron_ingot", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:bipod", 1, i("minecraft:iron_ingot", 2), i("minecraft:stick", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:extended_mag", 1, i("ceniza:magazine", 2), i("ceniza:spring", 1));
		r(Station.GUNSMITH_BENCH, "ceniza:drum_mag", 1, i("ceniza:magazine", 3), i("ceniza:spring", 2), i("minecraft:iron_ingot", 1));
		r(Station.GUNSMITH_BENCH, "ceniza:fast_mag", 1, i("ceniza:magazine", 1), i("ceniza:spring", 1), i("minecraft:leather", 1));
		r(Station.GUNSMITH_BENCH, "ceniza:padded_stock", 1, i("ceniza:wood_stock", 1), i("minecraft:leather", 2));
		r(Station.GUNSMITH_BENCH, "ceniza:tactical_stock", 1, i("ceniza:polymer_stock", 1), i("minecraft:iron_ingot", 1), i("minecraft:string", 2));
	}

	private StationRecipes() {
	}

	private static StationRecipe.Ingredient i(String id, int count) {
		return new StationRecipe.Ingredient(id, count);
	}

	private static void r(Station s, String result, int count, StationRecipe.Ingredient... ings) {
		BY_STATION.get(s).add(new StationRecipe(s, result, count, List.of(ings)));
	}

	public static List<StationRecipe> forStation(Station s) {
		return BY_STATION.get(s);
	}
}
