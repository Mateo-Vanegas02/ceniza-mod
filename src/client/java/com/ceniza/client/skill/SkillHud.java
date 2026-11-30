package com.ceniza.client.skill;

import com.ceniza.entity.MutationGate;
import com.ceniza.skill.Branch;
import com.ceniza.skill.SkillData;
import com.ceniza.skill.SkillNode;
import com.ceniza.skill.SkillSystem;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Avisos de experiencia, indicador de infección y la ficha del genetista al mirar a un zombi. */
public final class SkillHud {
	private static final class Popup {
		final Branch branch;
		int amount;
		boolean levelUp;
		int age;

		Popup(Branch branch, int amount, boolean levelUp) {
			this.branch = branch;
			this.amount = amount;
			this.levelUp = levelUp;
		}
	}

	private static final List<Popup> POPUPS = new ArrayList<>();
	private static final int LIFE = 70;
	private static LivingEntity looked;
	private static int lookedTicks;

	private SkillHud() {
	}

	static void register() {
		HudRenderCallback.EVENT.register(SkillHud::render);
	}

	static void popup(byte branch, int amount, boolean levelUp) {
		if (branch < 0 || branch >= Branch.values().length) return;
		Branch b = Branch.values()[branch];
		for (Popup p : POPUPS) {
			if (p.branch == b && p.age < 40 && !p.levelUp) {
				p.amount += amount;
				p.levelUp |= levelUp;
				p.age = 0;
				return;
			}
		}
		POPUPS.add(0, new Popup(b, amount, levelUp));
		while (POPUPS.size() > 5) POPUPS.remove(POPUPS.size() - 1);
	}

	static void tick(Minecraft mc) {
		for (Iterator<Popup> it = POPUPS.iterator(); it.hasNext(); ) {
			Popup p = it.next();
			if (++p.age > (p.levelUp ? LIFE * 2 : LIFE)) it.remove();
		}
		if (mc.player == null || mc.level == null) {
			looked = null;
			return;
		}
		if (mc.player.tickCount % 2 != 0) return;
		SkillData d = SkillSystem.clientView();
		if (!d.has(SkillNode.G_EYE)) {
			looked = null;
			return;
		}
		Entity cam = mc.getCameraEntity() != null ? mc.getCameraEntity() : mc.player;
		double range = 32.0;
		Vec3 eye = cam.getEyePosition();
		Vec3 end = eye.add(cam.getViewVector(1.0F).scale(range));
		var block = mc.level.clip(new net.minecraft.world.level.ClipContext(eye, end, net.minecraft.world.level.ClipContext.Block.COLLIDER,
			net.minecraft.world.level.ClipContext.Fluid.NONE, cam));
		if (block.getType() != net.minecraft.world.phys.HitResult.Type.MISS) end = block.getLocation();
		AABB box = cam.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1.0);
		EntityHitResult hit = ProjectileUtil.getEntityHitResult(cam, eye, end, box, e -> e instanceof Zombie && e.isAlive(), eye.distanceToSqr(end));
		if (hit != null && hit.getEntity() instanceof LivingEntity l) {
			looked = l;
			lookedTicks = 30;
		} else if (--lookedTicks <= 0) {
			looked = null;
		}
	}

	private static void render(GuiGraphics g, DeltaTracker delta) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.options.hideGui) return;
		Font font = mc.font;
		int w = g.guiWidth();
		int y = 6;

		// --- avisos de experiencia (arriba a la derecha)
		for (Popup p : POPUPS) {
			int life = p.levelUp ? LIFE * 2 : LIFE;
			float alpha = Mth.clamp((life - p.age) / 15.0F, 0.0F, 1.0F) * Mth.clamp(p.age / 3.0F + 0.3F, 0.0F, 1.0F);
			int a = Math.max(8, Math.round(alpha * 255)) << 24;
			String text = p.levelUp ? "✦ " + p.branch.title + " sube de nivel ✦" : "+" + p.amount + " " + p.branch.title;
			int tw = font.width(text);
			int x = w - tw - 8;
			g.fill(x - 4, y - 2, w - 4, y + 10, (Math.round(alpha * 0x88) << 24));
			g.fill(w - 6, y - 2, w - 4, y + 10, a | (p.branch.color & 0xFFFFFF));
			g.drawString(font, text, x, y, a | (p.levelUp ? 0xFFD54F : p.branch.color & 0xFFFFFF), true);
			y += 14;
		}

		// --- infección
		SkillData d = SkillSystem.clientView();
		if (d.infection > 0) {
			float prog = d.infectionProgress();
			int pct = Math.round(prog * 100);
			String text = "☣ Infección " + pct + " %";
			int tw = Math.max(font.width(text), 70);
			int x = w - tw - 8;
			int color = prog >= 0.75F ? 0xFFE04040 : prog >= 0.5F ? 0xFFE0A030 : 0xFF8FD16A;
			if (prog >= 1.0F && (mc.player.tickCount / 10) % 2 == 0) color = 0xFFFF2020;
			g.fill(x - 4, y - 2, w - 4, y + 15, 0x88000000);
			g.drawString(font, text, x, y, color, true);
			g.fill(x, y + 10, x + tw, y + 13, 0xFF202020);
			g.fill(x, y + 10, x + Math.max(1, Math.round(tw * prog)), y + 13, color);
			y += 20;
		}

		// --- ficha del genetista
		if (looked != null && looked.isAlive() && mc.screen == null) {
			renderIntel(g, font, d, looked, w, g.guiHeight());
		}
	}

	private static void renderIntel(GuiGraphics g, Font font, SkillData d, LivingEntity e, int w, int h) {
		List<String> lines = new ArrayList<>();
		List<Integer> colors = new ArrayList<>();
		MutationGate.Rule rule = MutationGate.rules().get(e.getType());
		lines.add(e.getType().getDescription().getString() + (rule != null ? "  ☣ mutación" : ""));
		colors.add(rule != null ? 0xFFFFB74D : 0xFFE0E0E0);
		lines.add("❤ " + Math.round(e.getHealth()) + " / " + Math.round(e.getMaxHealth()));
		colors.add(0xFFE57373);
		if (d.has(SkillNode.G_IDENTIFY)) {
			if (rule != null) {
				lines.add("Amenaza " + rule.tier() + " · " + rule.where());
				colors.add(0xFFB0B0B0);
			}
			ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
			String tip = ZombieIntel.tip(id.getPath());
			if (tip != null) {
				lines.add(tip);
				colors.add(0xFF9CCC65);
			}
			if (!d.bestiary.contains(id.toString())) {
				lines.add("Aún no estudiada: abátela para tu bestiario");
				colors.add(0xFF80CBC4);
			}
		}
		int tw = 0;
		for (String l : lines) tw = Math.max(tw, font.width(l));
		int x = w / 2 - tw / 2;
		int y = h / 2 + 14;
		g.fill(x - 4, y - 3, x + tw + 4, y + lines.size() * 10 + 1, 0x99000000);
		g.fill(x - 4, y - 3, x - 2, y + lines.size() * 10 + 1, 0xFF000000 | Branch.GENETICS.color);
		for (int i = 0; i < lines.size(); i++) {
			g.drawString(font, lines.get(i), x, y + i * 10, colors.get(i), true);
		}
	}
}
