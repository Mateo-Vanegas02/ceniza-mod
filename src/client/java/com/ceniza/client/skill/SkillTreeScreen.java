package com.ceniza.client.skill;

import com.ceniza.skill.Branch;
import com.ceniza.skill.Profession;
import com.ceniza.skill.RecipeGates;
import com.ceniza.skill.SkillData;
import com.ceniza.skill.SkillLevels;
import com.ceniza.skill.SkillNetworking;
import com.ceniza.skill.SkillNode;
import com.ceniza.skill.SkillSystem;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Pantalla del árbol (tecla P): seis ramas, tres rangos por rama y las recetas que abre cada nivel. */
public class SkillTreeScreen extends Screen {
	private static final int BG = 0xF0121410;
	private static final int PANEL = 0xFF1B1E18;
	private static final int BORDER = 0xFF3A4034;
	private static final int TEXT = 0xFFE6E2D3;
	private static final int MUTED = 0xFF8C8A7E;
	private static final int GOLD = 0xFFFFD54F;
	private static final int NODE = 26;

	private static final Map<SkillNode, Item> ICONS = new EnumMap<>(SkillNode.class);
	private static final Map<Branch, Item> BRANCH_ICONS = new EnumMap<>(Branch.class);
	private static Branch lastBranch = Branch.BALLISTICS;

	static {
		icon(SkillNode.B_STEADY, Items.TARGET); icon(SkillNode.B_RELOAD, Items.CLOCK); icon(SkillNode.B_CARE, Items.HONEYCOMB);
		icon(SkillNode.B_HANDLOAD, Items.GUNPOWDER); icon(SkillNode.B_TUNING, Items.SPYGLASS); icon(SkillNode.B_BREATH, Items.FEATHER);
		icon(SkillNode.B_FIELD, Items.TRIPWIRE_HOOK); icon(SkillNode.B_MARKSMAN, Items.SPECTRAL_ARROW); icon(SkillNode.B_ASSAULT, Items.BLAZE_POWDER);
		icon(SkillNode.B_ARMORER, Items.ANVIL);
		icon(SkillNode.E_BUILDER, Items.BRICKS); icon(SkillNode.E_MAINT, Items.CHAIN); icon(SkillNode.E_LATHE, Items.GRINDSTONE);
		icon(SkillNode.E_TOOLS, Items.IRON_PICKAXE); icon(SkillNode.E_PLATING, Items.IRON_CHESTPLATE); icon(SkillNode.E_SCAFFOLD, Items.SCAFFOLDING);
		icon(SkillNode.E_REPAIR, Items.SMITHING_TABLE); icon(SkillNode.E_MECHANIC, Items.PISTON); icon(SkillNode.E_FORTIFIER, Items.SHIELD);
		icon(SkillNode.E_ELECTRICIAN, Items.REDSTONE_TORCH);
		icon(SkillNode.G_EYE, Items.ENDER_EYE); icon(SkillNode.G_DISSECT, Items.SHEARS); icon(SkillNode.G_GLOVES, Items.LEATHER);
		icon(SkillNode.G_IDENTIFY, Items.WRITABLE_BOOK); icon(SkillNode.G_WEAKSPOT, Items.BONE); icon(SkillNode.G_ANTIBODY, Items.GLISTERING_MELON_SLICE);
		icon(SkillNode.G_TOXIN, Items.FERMENTED_SPIDER_EYE); icon(SkillNode.G_VIROLOGIST, Items.BREWING_STAND); icon(SkillNode.G_BIOENGINEER, Items.SCULK_SENSOR);
		icon(SkillNode.G_HUNTER, Items.CROSSBOW);
		icon(SkillNode.X_SAFE, Items.LEATHER_HELMET); icon(SkillNode.X_CHARGE, Items.TNT); icon(SkillNode.X_DRILL, Items.STONE_PICKAXE);
		icon(SkillNode.X_BLASTPROOF, Items.OBSIDIAN); icon(SkillNode.X_SHAPED, Items.FIRE_CHARGE); icon(SkillNode.X_INCENDIARY, Items.LAVA_BUCKET);
		icon(SkillNode.X_SHOCK, Items.WIND_CHARGE); icon(SkillNode.X_DEMOLISHER, Items.TNT_MINECART); icon(SkillNode.X_ARTIFICER, Items.MAGMA_CREAM);
		icon(SkillNode.X_GRENADIER, Items.FIREWORK_STAR);
		icon(SkillNode.M_CONSTITUTION, Items.APPLE); icon(SkillNode.M_FIRSTAID, Items.PAPER); icon(SkillNode.M_RECOVERY, Items.BREAD);
		icon(SkillNode.M_AURA, Items.GLOW_BERRIES); icon(SkillNode.M_TOUGH, Items.COOKED_BEEF); icon(SkillNode.M_IMMUNE, Items.HONEY_BOTTLE);
		icon(SkillNode.M_ADRENALINE, Items.SUGAR); icon(SkillNode.M_SURGEON, Items.GHAST_TEAR); icon(SkillNode.M_PARAMEDIC, Items.TOTEM_OF_UNDYING);
		icon(SkillNode.M_PHARMACIST, Items.GOLDEN_APPLE);
		icon(SkillNode.S_SOFTSTEP, Items.LEATHER_BOOTS); icon(SkillNode.S_STRIKE, Items.IRON_SWORD); icon(SkillNode.S_SCAVENGER, Items.CHEST);
		icon(SkillNode.S_HIDE, Items.LARGE_FERN); icon(SkillNode.S_ENDURANCE, Items.RABBIT_FOOT); icon(SkillNode.S_SILENT, Items.STONE_SWORD);
		icon(SkillNode.S_TRACKING, Items.COMPASS); icon(SkillNode.S_SHADOW, Items.ECHO_SHARD); icon(SkillNode.S_BERSERKER, Items.NETHERITE_AXE);
		icon(SkillNode.S_SCOUT, Items.MAP);
		BRANCH_ICONS.put(Branch.BALLISTICS, Items.TARGET);
		BRANCH_ICONS.put(Branch.ENGINEERING, Items.PISTON);
		BRANCH_ICONS.put(Branch.GENETICS, Items.ENDER_EYE);
		BRANCH_ICONS.put(Branch.EXPLOSIVES, Items.TNT);
		BRANCH_ICONS.put(Branch.MEDICINE, Items.GOLDEN_APPLE);
		BRANCH_ICONS.put(Branch.SURVIVAL, Items.COMPASS);
	}

	private static void icon(SkillNode n, Item i) {
		ICONS.put(n, i);
	}

	private Branch branch = lastBranch;
	private SkillNode confirm;
	private int px, py, pw, ph;
	private int recipeScroll;

	public SkillTreeScreen() {
		super(Component.literal("Árbol de especialidades"));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	protected void init() {
		pw = Math.min(width - 12, 430);
		ph = Math.min(height - 12, 248);
		px = (width - pw) / 2;
		py = (height - ph) / 2;
	}

	private SkillData data() {
		return SkillSystem.clientView();
	}

	// ------------------------------------------------------------------ geometría

	private int tabW() {
		return (pw - 8) / Branch.values().length;
	}

	private int leftW() {
		return Math.min(132, pw / 3);
	}

	private int treeX() {
		return px + leftW() + 10;
	}

	private int treeW() {
		return pw - leftW() - 14;
	}

	private int rowY(SkillNode.Tier tier) {
		int top = py + 44;
		int avail = ph - 44 - 26;
		int gap = avail / 3;
		return top + gap * tier.ordinal() + (gap - NODE) / 2;
	}

	private int nodeX(SkillNode n) {
		List<SkillNode> row = SkillNode.of(branch, n.tier);
		int idx = row.indexOf(n);
		int labelW = 54;
		int area = treeW() - labelW;
		int step = area / row.size();
		return treeX() + labelW + step * idx + (step - NODE) / 2;
	}

	private SkillNode nodeAt(double mx, double my) {
		for (SkillNode n : SkillNode.values()) {
			if (n.branch != branch) continue;
			int x = nodeX(n), y = rowY(n.tier);
			if (mx >= x && mx < x + NODE && my >= y && my < y + NODE) return n;
		}
		return null;
	}

	// ------------------------------------------------------------------ dibujo

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		super.render(g, mouseX, mouseY, partialTick);
		SkillData d = data();
		g.fill(px - 1, py - 1, px + pw + 1, py + ph + 1, BORDER);
		g.fill(px, py, px + pw, py + ph, BG);

		// pestañas
		int tw = tabW();
		for (Branch b : Branch.values()) {
			int x = px + 4 + tw * b.ordinal();
			boolean sel = b == branch;
			boolean hov = mouseX >= x && mouseX < x + tw - 2 && mouseY >= py + 4 && mouseY < py + 30;
			int col = 0xFF000000 | b.color;
			g.fill(x, py + 4, x + tw - 2, py + 30, sel ? darken(col, 0.45F) : hov ? 0xFF2A2E26 : PANEL);
			g.fill(x, py + 28, x + tw - 2, py + 30, sel ? col : darken(col, 0.6F));
			g.renderItem(new ItemStack(BRANCH_ICONS.get(b)), x + 3, py + 8);
			String name = font.plainSubstrByWidth(b.title, tw - 26);
			g.drawString(font, name, x + 21, py + 8, sel ? TEXT : MUTED, false);
			int pts = d.points(b);
			String lv = "Nv " + d.level(b) + (pts > 0 ? "  +" + pts : "");
			g.drawString(font, lv, x + 21, py + 18, pts > 0 ? GOLD : MUTED, false);
		}

		renderLeft(g, d, mouseX, mouseY);
		renderTree(g, d, mouseX, mouseY);

		// pie: plaga y bestiario
		String foot = "☣ Día " + SkillSystem.clientDay + " de la plaga · amenaza " + SkillSystem.clientThreat + "/5 · nivel total "
			+ d.totalLevel() + " · bestiario " + d.bestiary.size() + "/18";
		g.drawString(font, font.plainSubstrByWidth(foot, pw - 16), px + 8, py + ph - 12, 0xFFB35A4A, false);

		SkillNode hov = nodeAt(mouseX, mouseY);
		if (hov != null) g.renderComponentTooltip(font, tooltip(d, hov), mouseX, mouseY);
		else if (professionButtonHovered(mouseX, mouseY)) {
			g.renderTooltip(font, Component.literal("Elige qué hacías antes de la plaga: empiezas con nivel 2 en esa rama."), mouseX, mouseY);
		}
	}

	private void renderLeft(GuiGraphics g, SkillData d, int mouseX, int mouseY) {
		int x = px + 6, y = py + 36, w = leftW();
		int bottom = py + ph - 18;
		g.fill(x, y, x + w, bottom, PANEL);
		int col = 0xFF000000 | branch.color;
		int cx = x + 6;
		int cy = y + 5;
		g.drawString(font, branch.title, cx, cy, col, false);
		int level = d.level(branch);
		boolean main = d.isMain(branch);
		cy += 11;
		g.drawString(font, "Nivel " + level + " / " + SkillLevels.MAX_LEVEL, cx, cy, TEXT, false);
		cy += 10;
		g.drawString(font, level >= SkillLevels.MAX_LEVEL ? "Maestría completa" : main ? "Especialidad principal" : "Secundaria (tope nivel 5)", cx, cy,
			main ? GOLD : MUTED, false);
		cy += 12;
		// barra de experiencia
		long xp = d.xp(branch);
		float prog = SkillLevels.progress(xp);
		int bw = w - 12;
		g.fill(cx, cy, cx + bw, cy + 5, 0xFF0C0D0B);
		g.fill(cx, cy, cx + Math.max(1, Math.round(bw * prog)), cy + 5, col);
		cy += 7;
		String xpText = level >= SkillLevels.MAX_LEVEL ? xp + " xp" : xp + " / " + SkillLevels.xpFor(level + 1) + " xp";
		g.drawString(font, xpText, cx, cy, MUTED, false);
		cy += 11;
		int pts = d.points(branch);
		g.drawString(font, pts > 0 ? "Puntos libres: " + pts : "Sin puntos libres", cx, cy, pts > 0 ? GOLD : MUTED, false);
		cy += 12;
		for (FormattedCharSequence line : font.split(Component.literal(branch.blurb), w - 12)) {
			if (cy > bottom - 60) break;
			g.drawString(font, line, cx, cy, 0xFFA8A493, false);
			cy += 9;
		}
		cy += 4;
		// recetas que abre esta rama
		List<Map.Entry<ResourceLocation, RecipeGates.Gate>> gates = new ArrayList<>();
		for (var e : RecipeGates.all().entrySet()) if (e.getValue().branch() == branch) gates.add(e);
		gates.sort((a, b) -> Integer.compare(a.getValue().level(), b.getValue().level()));
		if (!gates.isEmpty() && cy < bottom - 30) {
			g.drawString(font, "Recetas de mesa", cx, cy, col, false);
			cy += 10;
			int rows = Math.max(1, (bottom - cy - 4) / 9);
			recipeScroll = Mth.clamp(recipeScroll, 0, Math.max(0, gates.size() - rows));
			for (int i = recipeScroll; i < gates.size() && i < recipeScroll + rows; i++) {
				var e = gates.get(i);
				boolean open = level >= e.getValue().level();
				Item item = BuiltInRegistries.ITEM.get(e.getKey());
				String name = item == Items.AIR ? e.getKey().getPath() : item.getDescription().getString();
				String line = (open ? "✔ " : "Nv" + e.getValue().level() + " ") + name;
				g.drawString(font, font.plainSubstrByWidth(line, w - 12), cx, cy, open ? 0xFF9CCC65 : MUTED, false);
				cy += 9;
			}
			if (gates.size() > rows) {
				g.drawString(font, "⇅", x + w - 10, bottom - 11, MUTED, false);
			}
		}

		// botón de profesión / profesión actual
		Profession prof = Profession.byId(d.profession);
		if (!d.professionChosen) {
			boolean hov = professionButtonHovered(mouseX, mouseY);
			int by = py + ph - 16;
			int bx = px + pw - 118;
			g.fill(bx, by - 1, bx + 112, by + 11, hov ? GOLD : 0xFF5A4A1A);
			g.drawString(font, "Elegir profesión", bx + 56 - font.width("Elegir profesión") / 2, by + 1, hov ? 0xFF000000 : GOLD, false);
		} else if (prof != null) {
			String s = "Antes: " + prof.title;
			g.drawString(font, s, px + pw - 8 - font.width(s), py + ph - 12, 0xFF000000 | prof.branch.color, false);
		}
	}

	private boolean professionButtonHovered(double mx, double my) {
		if (data().professionChosen) return false;
		int by = py + ph - 16;
		int bx = px + pw - 118;
		return mx >= bx && mx < bx + 112 && my >= by - 1 && my < by + 11;
	}

	private void renderTree(GuiGraphics g, SkillData d, int mouseX, int mouseY) {
		int x0 = treeX();
		int col = 0xFF000000 | branch.color;
		g.fill(x0, py + 36, x0 + treeW(), py + ph - 18, PANEL);
		// conexiones entre rangos
		for (SkillNode.Tier tier : new SkillNode.Tier[]{SkillNode.Tier.APPRENTICE, SkillNode.Tier.OFFICER}) {
			SkillNode.Tier next = SkillNode.Tier.values()[tier.ordinal() + 1];
			int y1 = rowY(tier) + NODE, y2 = rowY(next);
			int mid = (y1 + y2) / 2;
			List<SkillNode> a = SkillNode.of(branch, tier), b = SkillNode.of(branch, next);
			int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
			for (SkillNode n : a) {
				int cx = nodeX(n) + NODE / 2;
				g.fill(cx, y1, cx + 1, mid, d.has(n) ? col : BORDER);
				minX = Math.min(minX, cx); maxX = Math.max(maxX, cx);
			}
			for (SkillNode n : b) {
				int cx = nodeX(n) + NODE / 2;
				g.fill(cx, mid, cx + 1, y2, d.has(n) ? col : BORDER);
				minX = Math.min(minX, cx); maxX = Math.max(maxX, cx);
			}
			boolean lit = d.countIn(branch, tier) >= 2;
			g.fill(minX, mid, maxX + 1, mid + 1, lit ? col : BORDER);
		}
		// rótulos de rango
		for (SkillNode.Tier tier : SkillNode.Tier.values()) {
			int y = rowY(tier);
			g.drawString(font, tier.title, x0 + 6, y + 4, TEXT, false);
			String req = switch (tier) {
				case APPRENTICE -> "nv 1-3";
				case OFFICER -> "nv 4-7";
				case MASTER -> "nv 8 · elige 1";
			};
			g.drawString(font, req, x0 + 6, y + 14, MUTED, false);
		}
		// nodos
		long time = minecraft != null && minecraft.level != null ? minecraft.level.getGameTime() : 0;
		for (SkillNode n : SkillNode.values()) {
			if (n.branch != branch) continue;
			int x = nodeX(n), y = rowY(n.tier);
			boolean owned = d.has(n);
			String reason = d.blockReason(n);
			boolean can = reason == null;
			boolean hov = mouseX >= x && mouseX < x + NODE && mouseY >= y && mouseY < y + NODE;
			int border;
			if (owned) border = col;
			else if (can) border = ((time / 8) % 2 == 0) ? GOLD : darken(GOLD, 0.7F);
			else border = BORDER;
			if (n == confirm) border = 0xFFFF7043;
			g.fill(x - 1, y - 1, x + NODE + 1, y + NODE + 1, hov ? TEXT : border);
			g.fill(x, y, x + NODE, y + NODE, owned ? darken(col, 0.35F) : 0xFF0E100C);
			g.renderItem(new ItemStack(ICONS.getOrDefault(n, Items.BARRIER)), x + 5, y + 5);
			if (!owned && !can) {
				g.fill(x, y, x + NODE, y + NODE, 0xA0000000);
				String lv = String.valueOf(n.minLevel);
				if (d.level(branch) < n.minLevel) g.drawString(font, lv, x + NODE - font.width(lv) - 1, y + NODE - 9, MUTED, true);
			}
			if (n.cost > 1 && !owned) {
				g.drawString(font, "×" + n.cost, x + 1, y + 1, GOLD, true);
			}
			if (owned) g.drawString(font, "✔", x + NODE - 7, y + NODE - 9, 0xFFFFFFFF, true);
		}
		// texto de ayuda
		String help = confirm != null ? "Los caminos de Maestro son exclusivos: haz clic otra vez para confirmar." : "Haz clic en un nodo que brille para desbloquearlo.";
		g.drawString(font, font.plainSubstrByWidth(help, treeW() - 10), x0 + 6, py + 40, confirm != null ? 0xFFFF7043 : MUTED, false);
	}

	private List<Component> tooltip(SkillData d, SkillNode n) {
		List<Component> l = new ArrayList<>();
		l.add(Component.literal(n.title).withStyle(s -> s.withColor(n.branch.color).withBold(true)));
		l.add(Component.literal(n.tier.title + " · nivel " + n.minLevel + " · cuesta " + n.cost + " punto" + (n.cost > 1 ? "s" : "")).withStyle(ChatFormatting.DARK_GRAY));
		l.add(Component.literal(n.description).withStyle(ChatFormatting.GRAY));
		if (d.has(n)) {
			l.add(Component.literal("✔ Desbloqueado").withStyle(ChatFormatting.GREEN));
		} else {
			String r = d.blockReason(n);
			l.add(r == null ? Component.literal("Clic para desbloquear").withStyle(ChatFormatting.GOLD) : Component.literal(r).withStyle(ChatFormatting.RED));
		}
		return l;
	}

	// ------------------------------------------------------------------ entrada

	@Override
	public boolean mouseClicked(double mx, double my, int button) {
		if (button == 0) {
			int tw = tabW();
			for (Branch b : Branch.values()) {
				int x = px + 4 + tw * b.ordinal();
				if (mx >= x && mx < x + tw - 2 && my >= py + 4 && my < py + 30) {
					select(b);
					return true;
				}
			}
			if (professionButtonHovered(mx, my)) {
				minecraft.setScreen(new ProfessionScreen());
				return true;
			}
			SkillNode n = nodeAt(mx, my);
			if (n != null) {
				SkillData d = data();
				if (d.blockReason(n) == null) {
					if (n.tier == SkillNode.Tier.MASTER && confirm != n) {
						confirm = n;
					} else {
						confirm = null;
						ClientPlayNetworking.send(new SkillNetworking.UnlockPayload(n.id()));
					}
				}
				return true;
			}
			confirm = null;
		}
		return super.mouseClicked(mx, my, button);
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double sx, double sy) {
		if (mx < treeX()) {
			recipeScroll -= (int) Math.signum(sy);
			return true;
		}
		int next = Math.floorMod(branch.ordinal() - (int) Math.signum(sy), Branch.values().length);
		select(Branch.values()[next]);
		return true;
	}

	@Override
	public boolean keyPressed(int key, int scan, int mods) {
		if (SkillClient.KEY != null && SkillClient.KEY.matches(key, scan)) {
			onClose();
			return true;
		}
		if (key >= org.lwjgl.glfw.GLFW.GLFW_KEY_1 && key <= org.lwjgl.glfw.GLFW.GLFW_KEY_6) {
			select(Branch.values()[key - org.lwjgl.glfw.GLFW.GLFW_KEY_1]);
			return true;
		}
		return super.keyPressed(key, scan, mods);
	}

	private void select(Branch b) {
		branch = b;
		lastBranch = b;
		confirm = null;
		recipeScroll = 0;
	}

	private static int darken(int argb, float f) {
		int r = Math.round(((argb >> 16) & 255) * f), g = Math.round(((argb >> 8) & 255) * f), b = Math.round((argb & 255) * f);
		return 0xFF000000 | (r << 16) | (g << 8) | b;
	}
}
