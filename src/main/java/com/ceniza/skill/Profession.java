package com.ceniza.skill;

/** Lo que hacías antes de la plaga. Empiezas con nivel 2 en su rama. */
public enum Profession {
	SOLDIER("soldado", "Soldado", Branch.BALLISTICS, "Sabes disparar y cuidar un arma."),
	MECHANIC("mecanico", "Mecánico", Branch.ENGINEERING, "Arreglas lo que sea con chatarra."),
	BIOLOGIST("biologo", "Bióloga/o", Branch.GENETICS, "Trabajabas en el laboratorio donde empezó todo."),
	MINER("minero", "Minero/a", Branch.EXPLOSIVES, "Barrenos, dinamita y túneles."),
	PARAMEDIC("paramedico", "Paramédico/a", Branch.MEDICINE, "Has visto heridas peores que esta."),
	HUNTER("cazador", "Cazador/a", Branch.SURVIVAL, "Te mueves sin ruido y vives del monte.");

	public static final int START_LEVEL = 2;

	public final String id;
	public final String title;
	public final Branch branch;
	public final String blurb;

	Profession(String id, String title, Branch branch, String blurb) {
		this.id = id;
		this.title = title;
		this.branch = branch;
		this.blurb = blurb;
	}

	public static Profession byId(String id) {
		for (Profession p : values()) {
			if (p.id.equals(id)) {
				return p;
			}
		}
		return null;
	}
}
