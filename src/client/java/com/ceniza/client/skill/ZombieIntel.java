package com.ceniza.client.skill;

import java.util.Map;

/** Lo que sabe un genetista de cada especie: cómo combatirla. */
final class ZombieIntel {
	private static final Map<String, String> TIPS = Map.ofEntries(
		Map.entry("walker", "Lento. Apunta a la cabeza y que no te muerda: contagia."),
		Map.entry("runner", "Muy rápido pero frágil: retrocede y dispara."),
		Map.entry("brute", "Aguanta muchísimo y te lanza: distancia y explosivos."),
		Map.entry("bloater", "Revienta en esporas: mátalo de lejos, nunca a mano."),
		Map.entry("crawler", "Se esconde en la hierba y agarra tobillos: mira al suelo."),
		Map.entry("winged", "Vuela y se quema al sol: escopeta o espera al amanecer."),
		Map.entry("spitter", "Escupe ácido de lejos: cúbrete y flanquéalo."),
		Map.entry("screamer", "Su chillido llama a todos: mátalo primero y en silencio."),
		Map.entry("stalker", "Trepa y salta: no le des la espalda, el sangrado se acumula."),
		Map.entry("infested", "Se regenera: daño rápido y sostenido; el fuego ayuda."),
		Map.entry("flayed", "Salta y hace sangrar: escopeta a quemarropa y vendas."),
		Map.entry("centipede", "Corre por las paredes y envenena: ilumina las cuevas."),
		Map.entry("vomiter", "Tres escupitajos en abanico: muévete en lateral."),
		Map.entry("brood", "Al morir suelta reptantes: explosivos para la camada."),
		Map.entry("banshee", "Chillido largo y frecuente: rompe la línea de visión."),
		Map.entry("harpy", "Te sube muy alto: lleva cubo de agua o caída lenta."),
		Map.entry("alpha_stalker", "Invisible al acechar: busca los ojos que brillan."),
		Map.entry("colossus", "Golpea el suelo: salta en el impacto, usa armas pesadas.")
	);

	private ZombieIntel() {
	}

	static String tip(String path) {
		return TIPS.get(path);
	}
}
