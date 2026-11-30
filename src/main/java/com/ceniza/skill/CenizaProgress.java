package com.ceniza.skill;

import com.ceniza.entity.MutationGate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * Amenaza de la plaga (0-5) en un punto: combina los días del servidor con el nivel de los jugadores
 * que hay cerca. Los días marcan el mínimo; jugadores muy curtidos atraen mutaciones de hasta dos
 * tiers por encima de lo que toca por días, nunca más. Así un grupo veterano no se aburre y un
 * jugador nuevo que llega a un servidor viejo no se come de golpe todo lo peor... salvo si va con veteranos.
 */
public final class CenizaProgress {
	/** Nivel total (suma de las seis ramas) a partir del cual sube cada tier por nivel. */
	static final int[] LEVEL_TIERS = {6, 14, 22, 30, 38};
	static final double RADIUS = 96.0;

	private CenizaProgress() {
	}

	public static int levelTier(int totalLevel) {
		int t = 0;
		for (int threshold : LEVEL_TIERS) {
			if (totalLevel >= threshold) t++;
		}
		return t;
	}

	public static int threatTier(ServerLevel level, BlockPos pos) {
		int dayTier = MutationGate.dayTier(MutationGate.serverDay(level));
		int sum = 0, count = 0;
		double r2 = RADIUS * RADIUS;
		for (ServerPlayer p : level.players()) {
			if (p.isSpectator() || p.isCreative()) continue;
			if (p.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > r2) continue;
			sum += SkillSystem.get(p).totalLevel();
			count++;
		}
		if (count == 0) return dayTier;
		int levelTier = levelTier(Math.round(sum / (float) count));
		int tier = Math.max(dayTier, Math.min(levelTier, dayTier + 2));
		return Math.max(0, Math.min(5, tier));
	}
}
