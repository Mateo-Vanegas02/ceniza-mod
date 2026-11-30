package com.ceniza.client.gun;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Puntos de montaje de los accesorios en cada arma (unidades de modelo) y grupos de piezas que se ocultan
 * cuando se monta un accesorio en esa ranura. ARCHIVO GENERADO por gen2/emit_anchors.py.
 */
public final class GunAnchors {
	public static final List<String> SLOTS = List.of("optic", "muzzle", "under", "mag", "stock", "side");
	private static final Map<String, float[]> ANCHORS = new HashMap<>();
	private static final Map<String, List<String>> GROUPS = new HashMap<>();

	static {
		put("sport_pistol_22", new float[] {5.360F, 10.500F, 0.0F, 16.000F, 9.800F, 0.0F, 7.600F, 6.550F, 0.0F, 1.851F, 1.487F, -22.5F, Float.NaN, Float.NaN, Float.NaN, 8.000F, 6.550F, 0.0F}, "mag", "sight");
		put("compact_pistol", new float[] {5.990F, 10.800F, 0.0F, 11.800F, 9.800F, 0.0F, 9.100F, 6.550F, 0.0F, 1.851F, 1.487F, -22.5F, Float.NaN, Float.NaN, Float.NaN, 9.500F, 6.550F, 0.0F}, "mag", "sight");
		put("service_pistol", new float[] {7.040F, 11.000F, 0.0F, 14.300F, 9.800F, 0.0F, 11.600F, 6.550F, 0.0F, 1.851F, 1.487F, -22.5F, Float.NaN, Float.NaN, Float.NaN, 12.000F, 6.550F, 0.0F}, "mag", "sight");
		put("steel_pistol_45", new float[] {7.040F, 10.900F, 0.0F, 14.300F, 9.800F, 0.0F, 11.600F, 6.550F, 0.0F, 1.851F, 1.487F, -22.5F, Float.NaN, Float.NaN, Float.NaN, 12.000F, 6.550F, 0.0F}, "mag", "sight");
		put("revolver_357", new float[] {6.000F, 11.500F, 0.0F, Float.NaN, Float.NaN, Float.NaN, Float.NaN, Float.NaN, Float.NaN, Float.NaN, Float.NaN, Float.NaN, Float.NaN, Float.NaN, Float.NaN, 10.700F, 8.600F, 0.0F});
		put("revolver_44", new float[] {6.000F, 11.500F, 0.0F, Float.NaN, Float.NaN, Float.NaN, Float.NaN, Float.NaN, Float.NaN, Float.NaN, Float.NaN, Float.NaN, Float.NaN, Float.NaN, Float.NaN, 12.500F, 8.600F, 0.0F});
		put("heavy_pistol_50", new float[] {7.460F, 11.600F, 0.0F, 15.300F, 9.800F, 0.0F, 12.600F, 6.550F, 0.0F, 1.851F, 1.487F, -22.5F, Float.NaN, Float.NaN, Float.NaN, 13.000F, 6.550F, 0.0F}, "mag", "muzzle", "sight");
		put("machine_pistol", new float[] {6.620F, 11.000F, 0.0F, 13.300F, 9.800F, 0.0F, 10.600F, 6.550F, 0.0F, 1.851F, 1.487F, -22.5F, Float.NaN, Float.NaN, Float.NaN, 11.000F, 6.550F, 0.0F}, "mag", "sight", "under");
		put("smg_9mm", new float[] {3.600F, 11.000F, 0.0F, 14.000F, 9.900F, 0.0F, 11.000F, 7.800F, 0.0F, 6.100F, 8.400F, 0.0F, 0.000F, 11.000F, 0.0F, 10.000F, 7.800F, 0.0F}, "mag", "muzzle", "sight", "stock");
		put("compact_smg", new float[] {3.500F, 11.200F, 0.0F, 12.000F, 9.600F, 0.0F, 10.050F, 9.150F, 0.0F, 3.700F, 7.800F, 0.0F, -1.000F, 11.200F, 0.0F, 10.500F, 9.150F, 0.0F}, "mag", "sight", "stock");
		put("drum_smg_45", new float[] {3.600F, 11.200F, 0.0F, 17.000F, 10.000F, 0.0F, 10.800F, 8.800F, 0.0F, 4.800F, 8.600F, 0.0F, 0.000F, 11.200F, 0.0F, 9.600F, 8.800F, 0.0F}, "mag", "muzzle", "sight", "stock", "under");
		put("pdw_57", new float[] {3.200F, 12.100F, 0.0F, 13.500F, 8.400F, 0.0F, 10.800F, 7.400F, 0.0F, Float.NaN, Float.NaN, Float.NaN, Float.NaN, Float.NaN, Float.NaN, 10.600F, 7.400F, 0.0F}, "sight");
		put("sawed_off", new float[] {2.025F, 11.600F, 0.0F, 12.000F, 9.500F, 0.0F, 7.125F, 8.850F, 0.0F, Float.NaN, Float.NaN, Float.NaN, Float.NaN, Float.NaN, Float.NaN, 8.250F, 8.850F, 0.0F});
		put("double_barrel", new float[] {2.025F, 11.600F, 0.0F, 22.000F, 9.500F, 0.0F, 10.625F, 8.850F, 0.0F, Float.NaN, Float.NaN, Float.NaN, 0.000F, 11.600F, 0.0F, 13.250F, 8.850F, 0.0F}, "stock");
		put("pump_shotgun", new float[] {3.150F, 11.000F, 0.0F, 22.000F, 10.100F, 0.0F, 12.000F, 7.600F, 0.0F, Float.NaN, Float.NaN, Float.NaN, 0.000F, 11.000F, 0.0F, 14.500F, 8.250F, 0.0F}, "stock");
		put("semi_shotgun", new float[] {3.600F, 11.700F, 0.0F, 21.000F, 10.100F, 0.0F, 11.500F, 8.000F, 0.0F, Float.NaN, Float.NaN, Float.NaN, 0.000F, 11.000F, 0.0F, 11.000F, 8.000F, 0.0F}, "stock");
		put("lever_shotgun", new float[] {2.700F, 11.200F, 0.0F, 20.000F, 10.300F, 0.0F, 9.000F, 8.300F, 0.0F, Float.NaN, Float.NaN, Float.NaN, 0.000F, 11.200F, 0.0F, 8.000F, 8.300F, 0.0F}, "stock");
		put("drum_shotgun", new float[] {4.950F, 11.800F, 0.0F, 19.000F, 9.800F, 0.0F, 14.000F, 8.400F, 0.0F, 7.000F, 7.800F, 0.0F, 0.000F, 11.800F, 0.0F, 13.000F, 8.400F, 0.0F}, "mag", "muzzle", "sight", "stock");
		put("assault_rifle", new float[] {4.050F, 11.800F, 0.0F, 23.000F, 10.000F, 0.0F, 13.000F, 8.200F, 0.0F, 6.700F, 8.200F, 0.0F, 0.000F, 11.000F, 0.0F, 13.000F, 8.200F, 0.0F}, "mag", "muzzle", "stock");
		put("carbine_556", new float[] {4.050F, 11.700F, 0.0F, 21.000F, 9.800F, 0.0F, 13.500F, 8.200F, 0.0F, 6.500F, 8.000F, 0.0F, 0.000F, 11.000F, 0.0F, 14.000F, 8.200F, 0.0F}, "mag", "muzzle", "stock");
		put("bullpup_556", new float[] {4.000F, 11.200F, 0.0F, 21.000F, 9.400F, 0.0F, 11.100F, 7.400F, 0.0F, -1.400F, 7.400F, 0.0F, Float.NaN, Float.NaN, Float.NaN, 9.000F, 7.400F, 0.0F}, "mag", "muzzle", "sight", "under");
		put("rifle_545", new float[] {4.050F, 11.800F, 0.0F, 22.500F, 10.000F, 0.0F, 13.000F, 8.200F, 0.0F, 6.700F, 8.200F, 0.0F, 0.000F, 11.000F, 0.0F, 13.000F, 8.200F, 0.0F}, "mag", "muzzle", "stock");
		put("battle_rifle", new float[] {4.500F, 11.200F, 0.0F, 25.000F, 10.000F, 0.0F, 14.500F, 8.000F, 0.0F, 6.900F, 8.000F, 0.0F, 0.000F, 11.200F, 0.0F, 15.000F, 8.000F, 0.0F}, "mag", "muzzle", "sight", "stock");
		put("lever_22", new float[] {2.475F, 10.800F, 0.0F, 21.000F, 10.000F, 0.0F, 8.750F, 8.600F, 0.0F, Float.NaN, Float.NaN, Float.NaN, 0.000F, 10.800F, 0.0F, 8.000F, 8.600F, 0.0F}, "sight", "stock");
		put("lever_3030", new float[] {2.925F, 11.200F, 0.0F, 22.000F, 10.400F, 0.0F, 10.250F, 8.300F, 0.0F, Float.NaN, Float.NaN, Float.NaN, 0.000F, 11.200F, 0.0F, 10.000F, 8.300F, 0.0F}, "sight", "stock");
		put("semi_carbine", new float[] {3.600F, 11.000F, 0.0F, 22.000F, 10.100F, 0.0F, 12.500F, 8.000F, 0.0F, 5.600F, 8.400F, 0.0F, 0.000F, 11.000F, 0.0F, 13.000F, 8.000F, 0.0F}, "mag", "sight", "stock");
		put("dmr", new float[] {4.500F, 11.700F, 0.0F, 26.000F, 9.800F, 0.0F, 14.500F, 8.200F, 0.0F, 7.100F, 8.000F, 0.0F, 0.000F, 11.000F, 0.0F, 15.000F, 8.200F, 0.0F}, "mag", "muzzle", "stock");
		put("hunting_rifle", new float[] {4.050F, 11.500F, 0.0F, 27.000F, 9.900F, 0.0F, 14.000F, 8.100F, 0.0F, Float.NaN, Float.NaN, Float.NaN, 0.000F, 10.800F, 0.0F, 15.000F, 8.100F, 0.0F}, "stock");
		put("precision_338", new float[] {4.500F, 11.700F, 0.0F, 28.000F, 9.800F, 0.0F, 15.000F, 8.000F, 0.0F, 6.100F, 8.200F, 0.0F, 0.000F, 11.000F, 0.0F, 16.000F, 8.000F, 0.0F}, "mag", "muzzle", "stock", "under");
		put("antimateriel_50", new float[] {5.750F, 12.700F, 0.0F, 28.500F, 10.000F, 0.0F, 19.075F, 9.350F, 0.0F, 7.100F, 7.600F, 0.0F, -1.000F, 12.000F, 0.0F, 21.250F, 9.350F, 0.0F}, "mag", "muzzle", "stock", "under");
		put("lmg_556", new float[] {4.500F, 12.300F, 0.0F, 24.000F, 9.600F, 0.0F, 13.000F, 7.800F, 0.0F, Float.NaN, Float.NaN, Float.NaN, 0.000F, 11.600F, 0.0F, 12.000F, 7.800F, 0.0F}, "muzzle", "stock", "under");
		put("gpmg_762", new float[] {5.400F, 11.800F, 0.0F, 26.000F, 9.800F, 0.0F, 14.500F, 8.000F, 0.0F, Float.NaN, Float.NaN, Float.NaN, 0.000F, 11.800F, 0.0F, 13.000F, 8.000F, 0.0F}, "muzzle", "sight", "stock", "under");
		put("hmg_50", new float[] {2.000F, 12.600F, 0.0F, 30.000F, 9.300F, 0.0F, Float.NaN, Float.NaN, Float.NaN, Float.NaN, Float.NaN, Float.NaN, Float.NaN, Float.NaN, Float.NaN, 12.000F, 7.800F, 0.0F});
	}

	private GunAnchors() {
	}

	private static void put(String gun, float[] anchors, String... groups) {
		ANCHORS.put(gun, anchors);
		GROUPS.put(gun, List.of(groups));
	}

	public static boolean has(String gun) {
		return ANCHORS.containsKey(gun);
	}

	public static Map<String, List<String>> groups() {
		return GROUPS;
	}

	/** Grupo de piezas del arma que sustituye un accesorio de esa ranura. */
	public static String groupOf(String slot) {
		return slot.equals("optic") ? "sight" : slot;
	}

	/** {x, y, ángulo} del punto de montaje, o null si el arma no lo tiene. */
	public static float[] anchor(String gun, String slot) {
		float[] a = ANCHORS.get(gun);
		int i = SLOTS.indexOf(slot);
		if (a == null || i < 0 || Float.isNaN(a[i * 3])) return null;
		return new float[] {a[i * 3], a[i * 3 + 1], a[i * 3 + 2]};
	}
}
