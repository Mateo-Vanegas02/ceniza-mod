package com.ceniza.client.gun;

import java.util.List;
import java.util.Map;
import java.util.Set;

/** GENERADO por gen2/reticles.py: retículas por tipo de óptica, en el orden en que las recorre la tecla N. */
public final class OpticReticles {
	public static final Map<String, List<String>> SETS = Map.ofEntries(
		Map.entry("scope", List.of("duplex", "mildot", "bdc", "german4", "fine_cross", "pso")),
		Map.entry("acog", List.of("chevron", "horseshoe", "acog_cross")),
		Map.entry("nv", List.of("duplex", "mildot", "fine_cross")),
		Map.entry("thermal", List.of("thermal_box", "fine_cross", "thermal_chevron")),
		Map.entry("ring", List.of("ring", "ring_cross")),
		Map.entry("rpg", List.of("pgo")),
		Map.entry("reflex", List.of("dot", "circle_dot", "cross_dot", "t_dot", "chevron_dot")),
		Map.entry("holo", List.of("eotech", "two_dot", "segmented")));
	public static final Map<String, String> NAMES = Map.ofEntries(
		Map.entry("duplex", "Dúplex"),
		Map.entry("mildot", "Mil-dot"),
		Map.entry("bdc", "Compensación (BDC)"),
		Map.entry("german4", "Alemana nº 4"),
		Map.entry("fine_cross", "Cruz fina"),
		Map.entry("pso", "PSO-1"),
		Map.entry("chevron", "Chevron"),
		Map.entry("horseshoe", "Herradura"),
		Map.entry("acog_cross", "Cruz iluminada"),
		Map.entry("thermal_box", "Caja térmica"),
		Map.entry("thermal_chevron", "Chevron térmico"),
		Map.entry("ring", "Anillo"),
		Map.entry("ring_cross", "Anillo con cruz"),
		Map.entry("pgo", "PGO-7"),
		Map.entry("dot", "Punto"),
		Map.entry("circle_dot", "Círculo y punto"),
		Map.entry("cross_dot", "Cruz y punto"),
		Map.entry("t_dot", "T y punto"),
		Map.entry("chevron_dot", "Chevron y punto"),
		Map.entry("eotech", "Anillo 65 MOA"),
		Map.entry("two_dot", "Anillo y dos puntos"),
		Map.entry("segmented", "Anillo segmentado"));
	/** Retículas con marcas de caída propias: el HUD no añade las suyas. */
	public static final Set<String> HAS_BDC = Set.of("acog_cross", "bdc", "chevron", "horseshoe", "pgo", "pso");

	private OpticReticles() {
	}
}
