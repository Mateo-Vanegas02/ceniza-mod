package com.ceniza.skill;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Progreso de un jugador: experiencia por rama, nodos, profesión, infección y bestiario. Se guarda con el jugador. */
public final class SkillData {
	/** Infección: ticks de progreso hasta el 100 % (7 días de juego). */
	public static final int INFECTION_MAX = 7 * 24000;

	public final long[] xp = new long[Branch.values().length];
	/** Restos de experiencia fraccionaria (no se guardan). */
	public final double[] fraction = new double[Branch.values().length];
	public final EnumSet<SkillNode> nodes = EnumSet.noneOf(SkillNode.class);
	public String profession = "";
	public boolean professionChosen;
	public int infection;
	public final Set<String> bestiary = new HashSet<>();
	/** Vida al guardar: al entrar el juego la recorta a 20 antes de aplicar los corazones extra, así que la restauramos. */
	public float savedHealth;

	public static final Codec<SkillData> CODEC = RecordCodecBuilder.create(i -> i.group(
		Codec.LONG.listOf().optionalFieldOf("xp", List.of()).forGetter(d -> {
			List<Long> l = new ArrayList<>();
			for (long v : d.xp) l.add(v);
			return l;
		}),
		Codec.STRING.listOf().optionalFieldOf("nodes", List.of()).forGetter(d -> d.nodes.stream().map(SkillNode::id).toList()),
		Codec.STRING.optionalFieldOf("profession", "").forGetter(d -> d.profession),
		Codec.BOOL.optionalFieldOf("chosen", false).forGetter(d -> d.professionChosen),
		Codec.INT.optionalFieldOf("infection", 0).forGetter(d -> d.infection),
		Codec.STRING.listOf().optionalFieldOf("bestiary", List.of()).forGetter(d -> new ArrayList<>(d.bestiary)),
		Codec.FLOAT.optionalFieldOf("hp", 0.0F).forGetter(d -> d.savedHealth)
	).apply(i, SkillData::fromCodec));

	public SkillData() {
	}

	private static SkillData fromCodec(List<Long> xp, List<String> nodes, String profession, boolean chosen, int infection, List<String> bestiary, float hp) {
		SkillData d = new SkillData();
		d.savedHealth = hp;
		for (int k = 0; k < Math.min(xp.size(), d.xp.length); k++) {
			d.xp[k] = Math.max(0, xp.get(k));
		}
		for (String id : nodes) {
			SkillNode n = SkillNode.byId(id);
			if (n != null) d.nodes.add(n);
		}
		d.profession = profession;
		d.professionChosen = chosen;
		d.infection = Math.max(0, infection);
		d.bestiary.addAll(bestiary);
		return d;
	}

	public SkillData copy() {
		SkillData d = fromCodec(List.of(), List.of(), profession, professionChosen, infection, new ArrayList<>(bestiary), savedHealth);
		System.arraycopy(xp, 0, d.xp, 0, xp.length);
		d.nodes.addAll(nodes);
		return d;
	}

	public long xp(Branch b) {
		return xp[b.ordinal()];
	}

	public int level(Branch b) {
		return SkillLevels.levelFor(xp[b.ordinal()]);
	}

	/** Suma de los niveles de las seis ramas (0-60; en la práctica hasta 40 con el tope de ramas principales). */
	public int totalLevel() {
		int t = 0;
		for (Branch b : Branch.values()) t += level(b);
		return t;
	}

	public int spent(Branch b) {
		int s = 0;
		for (SkillNode n : nodes) {
			if (n.branch == b) s += n.cost;
		}
		return s;
	}

	public int points(Branch b) {
		return Math.max(0, level(b) - spent(b));
	}

	public boolean has(SkillNode n) {
		return nodes.contains(n);
	}

	/** Ramas que han pasado del tope de rama secundaria. */
	public int mainBranches() {
		int c = 0;
		for (Branch b : Branch.values()) {
			if (level(b) > SkillLevels.SECONDARY_CAP) c++;
		}
		return c;
	}

	public boolean isMain(Branch b) {
		return level(b) > SkillLevels.SECONDARY_CAP;
	}

	public int countIn(Branch b, SkillNode.Tier tier) {
		int c = 0;
		for (SkillNode n : nodes) {
			if (n.branch == b && n.tier == tier) c++;
		}
		return c;
	}

	/** Motivo por el que no se puede desbloquear (null = se puede). */
	public String blockReason(SkillNode n) {
		if (has(n)) return "Ya lo tienes.";
		if (level(n.branch) < n.minLevel) return "Necesitas " + n.branch.title + " nivel " + n.minLevel + ".";
		if (n.tier == SkillNode.Tier.OFFICER && countIn(n.branch, SkillNode.Tier.APPRENTICE) < 2) {
			return "Necesitas 2 nodos de Aprendiz de esta rama.";
		}
		if (n.tier == SkillNode.Tier.MASTER) {
			if (countIn(n.branch, SkillNode.Tier.MASTER) > 0) return "Ya elegiste tu camino de Maestro en esta rama.";
			if (countIn(n.branch, SkillNode.Tier.OFFICER) < 2) return "Necesitas 2 nodos de Oficial de esta rama.";
		}
		if (points(n.branch) < n.cost) return "Te faltan puntos (cuesta " + n.cost + ").";
		return null;
	}

	public float infectionProgress() {
		return Math.min(1.0F, infection / (float) INFECTION_MAX);
	}
}
