package com.ceniza.skill;

/** Las seis especialidades. El orden es el de las pestañas y el del guardado. */
public enum Branch {
	BALLISTICS("balistica", "Balística", 0xD9A441, "Armas de fuego: disparar, fabricar armas y munición."),
	ENGINEERING("ingenieria", "Ingeniería", 0x6FA8DC, "Construir, minar, el torno y las máquinas (y vehículos más adelante)."),
	GENETICS("genetica", "Genética", 0x7FC46A, "Estudiar a los zombis y sus mutaciones, resistir la infección."),
	EXPLOSIVES("explosivos", "Explosivos", 0xE06666, "Granadas, cohetes, TNT y demolición."),
	MEDICINE("medicina", "Medicina", 0xE88BB0, "Curar, resistir heridas y mantener vivo al grupo."),
	SURVIVAL("supervivencia", "Supervivencia", 0xA08CD6, "Sigilo, cuerpo a cuerpo, saqueo y aguantar noches.");

	public final String id;
	public final String title;
	public final int color;
	public final String blurb;

	Branch(String id, String title, int color, String blurb) {
		this.id = id;
		this.title = title;
		this.color = color;
		this.blurb = blurb;
	}

	public static Branch byId(String id) {
		for (Branch b : values()) {
			if (b.id.equalsIgnoreCase(id) || b.name().equalsIgnoreCase(id)) {
				return b;
			}
		}
		return null;
	}
}
