package com.ceniza.skill;

/**
 * Curva de niveles: pensada para una partida larga. Experiencia total para llegar a cada nivel:
 * 1 = 200, 2 = 800, 3 = 2.000, 4 = 4.000, 5 = 7.000, 6 = 11.200, 7 = 16.800, 8 = 24.000,
 * 9 = 33.000, 10 = 44.000. Un zombi común abatido da entre 5 y 20 puntos a la rama con que lo mataste.
 */
public final class SkillLevels {
	public static final int MAX_LEVEL = 10;
	/** Nivel máximo de una rama que no es principal. */
	public static final int SECONDARY_CAP = 5;

	private SkillLevels() {
	}

	/** Experiencia acumulada necesaria para alcanzar el nivel {@code level}. */
	public static long xpFor(int level) {
		if (level <= 0) {
			return 0;
		}
		long l = Math.min(level, MAX_LEVEL);
		return 100L * l * (l + 1) * (l + 2) / 3L;
	}

	public static int levelFor(long xp) {
		int level = 0;
		while (level < MAX_LEVEL && xp >= xpFor(level + 1)) {
			level++;
		}
		return level;
	}

	/** Progreso dentro del nivel actual, de 0 a 1. */
	public static float progress(long xp) {
		int level = levelFor(xp);
		if (level >= MAX_LEVEL) {
			return 1.0F;
		}
		long from = xpFor(level), to = xpFor(level + 1);
		return (float) (xp - from) / (float) (to - from);
	}
}
