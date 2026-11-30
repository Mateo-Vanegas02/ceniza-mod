package com.ceniza.skill;

import java.util.ArrayList;
import java.util.List;

import static com.ceniza.skill.Branch.*;
import static com.ceniza.skill.SkillNode.Tier.*;

/**
 * Todos los nodos del árbol. Cada rama tiene 3 de Aprendiz, 4 de Oficial y 3 de Maestro (solo se puede
 * elegir uno). Con 10 niveles por rama hay 10 puntos, y todos los nodos de una rama cuestan 12:
 * nunca se puede tener todo, hay que elegir.
 */
public enum SkillNode {
	// ---------------------------------------------------------------- Balística
	B_STEADY(BALLISTICS, APPRENTICE, 1, 1, "Manos firmes", "Retroceso de las armas -15 %."),
	B_RELOAD(BALLISTICS, APPRENTICE, 2, 1, "Recarga rápida", "Recargas un 15 % más rápido."),
	B_CARE(BALLISTICS, APPRENTICE, 3, 1, "Cuidado del arma", "Tus armas se desgastan un 25 % menos."),
	B_HANDLOAD(BALLISTICS, OFFICER, 4, 1, "Recarga artesanal", "+20 % de unidades al fabricar en las mesas (munición, piezas)."),
	B_TUNING(BALLISTICS, OFFICER, 5, 1, "Ajuste fino", "Dispersión -15 % desde la cadera y apuntando."),
	B_BREATH(BALLISTICS, OFFICER, 6, 2, "Respiración controlada", "El balanceo de la mira al apuntar baja un 40 %."),
	B_FIELD(BALLISTICS, OFFICER, 7, 2, "Mecánica de campo", "Las armas desgastadas se encasquillan un 60 % menos."),
	B_MARKSMAN(BALLISTICS, MASTER, 8, 3, "Tirador", "Disparos a la cabeza +30 % de daño, dispersión -25 %, balanceo -40 %."),
	B_ASSAULT(BALLISTICS, MASTER, 8, 3, "Asalto", "Retroceso -30 % y recarga un 35 % más rápida."),
	B_ARMORER(BALLISTICS, MASTER, 8, 3, "Armero", "Desgaste -70 %, nunca te encasquillas y +40 % de unidades al fabricar."),

	// ---------------------------------------------------------------- Ingeniería
	E_BUILDER(ENGINEERING, APPRENTICE, 1, 1, "Constructor", "Alcanzas bloques 1 bloque más lejos."),
	E_MAINT(ENGINEERING, APPRENTICE, 2, 1, "Mantenimiento", "Tus armas se desgastan un 15 % menos."),
	E_LATHE(ENGINEERING, APPRENTICE, 3, 1, "Taller eficiente", "+15 % de unidades al fabricar en las mesas."),
	E_TOOLS(ENGINEERING, OFFICER, 4, 1, "Herramientas afiladas", "Minas un 20 % más rápido."),
	E_PLATING(ENGINEERING, OFFICER, 5, 1, "Blindaje casero", "+2 de armadura."),
	E_SCAFFOLD(ENGINEERING, OFFICER, 6, 2, "Andamios", "+1 bloque de alcance y aguantas 3 bloques más de caída sin daño."),
	E_REPAIR(ENGINEERING, OFFICER, 7, 2, "Reparación en campo", "Cada 20 s reparas un poco la herramienta y la armadura que llevas."),
	E_MECHANIC(ENGINEERING, MASTER, 8, 3, "Mecánico", "Minas un 40 % más rápido y reparas el triple de rápido. (Vehículos en una fase futura.)"),
	E_FORTIFIER(ENGINEERING, MASTER, 8, 3, "Fortificador", "+4 de armadura, +2 de dureza y +30 % de resistencia al empuje."),
	E_ELECTRICIAN(ENGINEERING, MASTER, 8, 3, "Electricista", "Visión nocturna permanente y +2 bloques de alcance."),

	// ---------------------------------------------------------------- Genética
	G_EYE(GENETICS, APPRENTICE, 1, 1, "Ojo clínico", "Al mirar a un zombi ves su especie y su vida."),
	G_DISSECT(GENETICS, APPRENTICE, 2, 1, "Disección", "+50 % de experiencia de Genética al abatir zombis."),
	G_GLOVES(GENETICS, APPRENTICE, 3, 1, "Guantes de látex", "La probabilidad de infectarte por mordedura baja a la mitad."),
	G_IDENTIFY(GENETICS, OFFICER, 4, 1, "Identificar mutaciones", "Al mirar a un zombi ves su amenaza, dónde vive y cómo combatirlo."),
	G_WEAKSPOT(GENETICS, OFFICER, 5, 1, "Puntos débiles", "+15 % de daño contra los zombis de Ceniza."),
	G_ANTIBODY(GENETICS, OFFICER, 6, 2, "Anticuerpos", "La infección avanza a la mitad de velocidad y el sangrado dura menos."),
	G_TOXIN(GENETICS, OFFICER, 7, 2, "Resistencia tóxica", "Inmune al veneno, la náusea y el hambre de las esporas."),
	G_VIROLOGIST(GENETICS, MASTER, 8, 3, "Virólogo", "Inmune a la infección y curas poco a poco la de tus aliados cercanos."),
	G_BIOENGINEER(GENETICS, MASTER, 8, 3, "Bioingeniero", "Agachado, los zombis comunes te pierden el rastro; +15 % de daño a mutaciones."),
	G_HUNTER(GENETICS, MASTER, 8, 3, "Cazador de mutantes", "+35 % de daño a mutaciones, doble experiencia por ellas y las ves brillar de cerca."),

	// ---------------------------------------------------------------- Explosivos
	X_SAFE(EXPLOSIVES, APPRENTICE, 1, 1, "Mano segura", "Recibes un 35 % menos de daño por explosiones."),
	X_CHARGE(EXPLOSIVES, APPRENTICE, 2, 1, "Carga extra", "Tus explosiones hacen +15 % de daño a las criaturas."),
	X_DRILL(EXPLOSIVES, APPRENTICE, 3, 1, "Barrenero", "Minas un 15 % más rápido."),
	X_BLASTPROOF(EXPLOSIVES, OFFICER, 4, 1, "Traje antiexplosivos", "Recibes un 60 % menos de daño por explosiones y casi no te empujan."),
	X_SHAPED(EXPLOSIVES, OFFICER, 5, 1, "Carga dirigida", "Tus explosiones hacen +30 % de daño (se suma a Carga extra)."),
	X_INCENDIARY(EXPLOSIVES, OFFICER, 6, 2, "Incendiario", "Tus explosiones prenden fuego a lo que dañan."),
	X_SHOCK(EXPLOSIVES, OFFICER, 7, 2, "Onda de choque", "Tus explosiones ralentizan y debilitan 4 s."),
	X_DEMOLISHER(EXPLOSIVES, MASTER, 8, 3, "Demoledor", "Tus explosiones hacen +60 % de daño y no te hacen daño a ti."),
	X_ARTIFICER(EXPLOSIVES, MASTER, 8, 3, "Artificiero", "Inmune a todo daño por explosión y al fuego."),
	X_GRENADIER(EXPLOSIVES, MASTER, 8, 3, "Granadero", "Tus explosiones aturden (lentitud IV) y +30 % de unidades al fabricar."),

	// ---------------------------------------------------------------- Medicina
	M_CONSTITUTION(MEDICINE, APPRENTICE, 1, 1, "Constitución", "+2 de vida máxima (1 corazón)."),
	M_FIRSTAID(MEDICINE, APPRENTICE, 2, 1, "Primeros auxilios", "El sangrado te dura la mitad."),
	M_RECOVERY(MEDICINE, APPRENTICE, 3, 1, "Recuperación", "Regeneras 1 de vida cada 12 s si no tienes hambre."),
	M_AURA(MEDICINE, OFFICER, 4, 1, "Botiquín de campo", "Tú y tus aliados a 8 bloques regeneráis 1 de vida cada 10 s."),
	M_TOUGH(MEDICINE, OFFICER, 5, 1, "Cuerpo curtido", "+4 de vida máxima (2 corazones)."),
	M_IMMUNE(MEDICINE, OFFICER, 6, 2, "Sistema inmune", "La infección avanza un 30 % más lento."),
	M_ADRENALINE(MEDICINE, OFFICER, 7, 2, "Adrenalina", "Al bajar del 30 % de vida: regeneración II y velocidad 6 s (cada 90 s)."),
	M_SURGEON(MEDICINE, MASTER, 8, 3, "Cirujano", "+6 de vida máxima e inmune al sangrado."),
	M_PARAMEDIC(MEDICINE, MASTER, 8, 3, "Paramédico", "Tu botiquín cura el doble, llega a 16 bloques y da velocidad a tus aliados."),
	M_PHARMACIST(MEDICINE, MASTER, 8, 3, "Farmacéutico", "La infección avanza un 70 % más lento y una manzana dorada la cura."),

	// ---------------------------------------------------------------- Supervivencia
	S_SOFTSTEP(SURVIVAL, APPRENTICE, 1, 1, "Pisada suave", "Agachado, los zombis a más de 10 bloques te pierden el rastro."),
	S_STRIKE(SURVIVAL, APPRENTICE, 2, 1, "Golpe certero", "+1 de daño cuerpo a cuerpo."),
	S_SCAVENGER(SURVIVAL, APPRENTICE, 3, 1, "Saqueador", "+1 de suerte: mejor botín en cofres."),
	S_HIDE(SURVIVAL, OFFICER, 4, 1, "Esconderse", "Agachado, los zombis a más de 5 bloques te pierden el rastro."),
	S_ENDURANCE(SURVIVAL, OFFICER, 5, 1, "Resistencia", "+5 % de velocidad y +2 de vida máxima."),
	S_SILENT(SURVIVAL, OFFICER, 6, 2, "Remate silencioso", "+50 % de daño cuerpo a cuerpo a quien no te está persiguiendo."),
	S_TRACKING(SURVIVAL, OFFICER, 7, 2, "Rastreo", "Agachado, los zombis a 24 bloques brillan a través de las paredes."),
	S_SHADOW(SURVIVAL, MASTER, 8, 3, "Sombra", "Agachado y a oscuras eres invisible."),
	S_BERSERKER(SURVIVAL, MASTER, 8, 3, "Berserker", "+3 de daño cuerpo a cuerpo, +15 % de velocidad de ataque y robas un 15 % de vida."),
	S_SCOUT(SURVIVAL, MASTER, 8, 3, "Explorador", "+10 % de velocidad, +2 de suerte y visión nocturna.");

	public enum Tier {
		APPRENTICE("Aprendiz"), OFFICER("Oficial"), MASTER("Maestro");

		public final String title;

		Tier(String title) {
			this.title = title;
		}
	}

	public final Branch branch;
	public final Tier tier;
	public final int minLevel;
	public final int cost;
	public final String title;
	public final String description;

	SkillNode(Branch branch, Tier tier, int minLevel, int cost, String title, String description) {
		this.branch = branch;
		this.tier = tier;
		this.minLevel = minLevel;
		this.cost = cost;
		this.title = title;
		this.description = description;
	}

	public String id() {
		return name().toLowerCase(java.util.Locale.ROOT);
	}

	public static SkillNode byId(String id) {
		try {
			return valueOf(id.toUpperCase(java.util.Locale.ROOT));
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	public static List<SkillNode> of(Branch branch, Tier tier) {
		List<SkillNode> out = new ArrayList<>();
		for (SkillNode n : values()) {
			if (n.branch == branch && n.tier == tier) {
				out.add(n);
			}
		}
		return out;
	}

	/** Nodos de la fila anterior que hacen falta para abrir uno de esta. */
	public int requiredFromPreviousTier() {
		return tier == APPRENTICE ? 0 : 2;
	}
}
