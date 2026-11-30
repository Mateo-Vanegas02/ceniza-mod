package com.ceniza.client.manual;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import com.ceniza.client.manual.ManualPage.Block;
import com.ceniza.client.manual.ManualPage.Category;
import com.ceniza.client.manual.ManualPage.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

/**
 * Pantalla del manual: pestañas de categoría arriba, buscador y lista a la izquierda, página a la derecha.
 * Los objetos de las páginas se pueden pulsar para saltar a su entrada; "◀" vuelve atrás.
 */
public class ManualScreen extends Screen {
	private static final int BG = 0xF2141613, BORDER = 0xFF4A5243, LIST_BG = 0xFF1B1E19, PAGE_BG = 0xFF1F231D;
	private static final int ACCENT = 0xFFE0A93B, TEXT = 0xFFE4E4DA, MUTED = 0xFF98A08E, SELECTED = 0xFF35452A, HOVER = 0xFF2A3125;
	private static final int BAR_BG = 0xFF33382E, BAR_FG = 0xFF8DB255, LINK = 0x40E0A93B;
	private static final int ROW = 18, GROUP_ROW = 13;

	private static String lastEntry;
	private static int lastCategory;

	private final ManualContent content;
	private final Deque<Entry> history = new ArrayDeque<>();
	private int category;
	private Entry entry;
	private String search = "";
	private boolean searchFocused;
	private double listScroll, pageScroll;
	private int listHeight, pageHeight;

	private int px, py, pw, ph, lx, ly, lw, lh, gx, gy, gw, gh;
	/** Zonas pulsables de la página dibujada en este fotograma. */
	private final List<Link> links = new ArrayList<>();
	private ItemStack hoveredStack = ItemStack.EMPTY;
	private Component hoveredText;

	private record Link(int x, int y, int w, int h, Entry target) {
		boolean contains(double mx, double my) {
			return mx >= x && mx < x + w && my >= y && my < y + h;
		}
	}

	private record Row(Entry entry, String group) {
	}

	public ManualScreen(String openKey) {
		super(Component.literal("Manual de campo"));
		this.content = ManualContent.build();
		Entry target = openKey != null ? content.byKey.get(openKey) : null;
		if (target == null && lastEntry != null) target = content.byKey.get(lastEntry);
		if (target != null) {
			select(target, false);
		} else {
			category = Mth.clamp(lastCategory, 0, content.categories.size() - 1);
			Category c = content.categories.get(category);
			entry = c.entries.isEmpty() ? null : c.entries.get(0);
		}
	}

	@Override
	protected void init() {
		pw = Math.min(width - 12, 460);
		ph = Math.min(height - 12, 270);
		px = (width - pw) / 2;
		py = (height - ph) / 2;
		lx = px + 6;
		ly = py + 32;
		lw = Math.min(140, pw / 3);
		lh = ph - 38;
		gx = lx + lw + 6;
		gy = ly;
		gw = px + pw - 6 - gx;
		gh = lh;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	// ------------------------------------------------------------------ navegación

	private void select(Entry e, boolean remember) {
		if (e == null) return;
		if (remember && entry != null && entry != e) history.push(entry);
		entry = e;
		pageScroll = 0;
		int idx = content.categories.indexOf(e.category);
		if (idx >= 0) category = idx;
		lastEntry = e.key;
		lastCategory = category;
	}

	private void click() {
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
	}

	private List<Row> rows() {
		List<Row> rows = new ArrayList<>();
		String q = ManualContent.fold(search.trim());
		String lastGroup = null;
		for (Category c : content.categories) {
			if (q.isEmpty() && c != content.categories.get(category)) continue;
			for (Entry e : c.entries) {
				if (!q.isEmpty() && !e.searchText().contains(q)) continue;
				String group = q.isEmpty() ? e.group : c.title.getString();
				rows.add(new Row(e, group != null && !group.isEmpty() && !group.equals(lastGroup) ? group : null));
				if (group != null && !group.isEmpty()) lastGroup = group;
			}
		}
		return rows;
	}

	// ------------------------------------------------------------------ dibujo

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		super.render(g, mouseX, mouseY, partialTick);
		hoveredStack = ItemStack.EMPTY;
		hoveredText = null;
		links.clear();

		g.fill(px - 1, py - 1, px + pw + 1, py + ph + 1, BORDER);
		g.fill(px, py, px + pw, py + ph, BG);
		drawTabs(g, mouseX, mouseY);
		drawList(g, mouseX, mouseY);
		drawPage(g, mouseX, mouseY);

		if (!hoveredStack.isEmpty()) {
			g.renderTooltip(font, hoveredStack, mouseX, mouseY);
		} else if (hoveredText != null) {
			g.renderTooltip(font, hoveredText, mouseX, mouseY);
		}
	}

	private void drawTabs(GuiGraphics g, int mx, int my) {
		int x = px + 6;
		for (int i = 0; i < content.categories.size(); i++) {
			Category c = content.categories.get(i);
			boolean sel = i == category && search.isEmpty();
			boolean hov = mx >= x && mx < x + 22 && my >= py + 5 && my < py + 27;
			g.fill(x, py + 5, x + 22, py + 27, sel ? ACCENT : hov ? HOVER : LIST_BG);
			g.fill(x + 1, py + 6, x + 21, py + 26, sel ? SELECTED : LIST_BG);
			g.renderItem(c.icon, x + 3, py + 8);
			if (hov) hoveredText = c.title;
			x += 24;
		}
		String title = "MANUAL DE CAMPO";
		int tx = px + pw - 8 - font.width(title);
		if (tx > x + 4) {
			g.drawString(font, title, tx, py + 8, ACCENT, false);
			String sub = search.isEmpty() ? content.categories.get(category).title.getString() : "Búsqueda";
			g.drawString(font, sub, px + pw - 8 - font.width(sub), py + 18, MUTED, false);
		}
	}

	private void drawList(GuiGraphics g, int mx, int my) {
		g.fill(lx, ly, lx + lw, ly + lh, LIST_BG);
		// Buscador.
		int sy = ly + 2;
		g.fill(lx + 2, sy, lx + lw - 2, sy + 13, searchFocused ? BORDER : 0xFF2A2E26);
		g.fill(lx + 3, sy + 1, lx + lw - 3, sy + 12, 0xFF101210);
		boolean blink = searchFocused && (System.currentTimeMillis() / 500) % 2 == 0;
		String shown = search.isEmpty() && !searchFocused ? "Buscar…" : search + (blink ? "_" : "");
		g.drawString(font, font.plainSubstrByWidth(shown, lw - 10), lx + 6, sy + 3, search.isEmpty() && !searchFocused ? MUTED : TEXT, false);

		int top = ly + 18, bottom = ly + lh - 2;
		List<Row> rows = rows();
		int total = 0;
		for (Row r : rows) total += ROW + (r.group != null ? GROUP_ROW : 0);
		listHeight = total;
		listScroll = Mth.clamp(listScroll, 0, Math.max(0, total - (bottom - top)));

		g.enableScissor(lx, top, lx + lw, bottom);
		int y = top - (int) listScroll;
		for (Row r : rows) {
			if (r.group != null) {
				if (y + GROUP_ROW > top && y < bottom) g.drawString(font, font.plainSubstrByWidth(r.group.toUpperCase(), lw - 8), lx + 4, y + 3, ACCENT, false);
				y += GROUP_ROW;
			}
			if (y + ROW > top && y < bottom) {
				boolean hov = mx >= lx && mx < lx + lw && my >= Math.max(y, top) && my < Math.min(y + ROW, bottom);
				if (r.entry == entry) g.fill(lx + 1, y, lx + lw - 1, y + ROW, SELECTED);
				else if (hov) g.fill(lx + 1, y, lx + lw - 1, y + ROW, HOVER);
				g.renderItem(r.entry.icon, lx + 3, y + 1);
				g.drawString(font, font.plainSubstrByWidth(r.entry.title, lw - 26), lx + 22, y + 5, r.entry == entry ? ACCENT : TEXT, false);
				if (hov) links.add(new Link(lx, Math.max(y, top), lw, Math.min(y + ROW, bottom) - Math.max(y, top), r.entry));
			}
			y += ROW;
		}
		if (rows.isEmpty()) g.drawString(font, "Sin resultados", lx + 6, top + 4, MUTED, false);
		g.disableScissor();
		scrollbar(g, lx + lw - 3, top, bottom, listScroll, total);
	}

	private void scrollbar(GuiGraphics g, int x, int top, int bottom, double scroll, int total) {
		int view = bottom - top;
		if (total <= view) return;
		int barH = Math.max(12, view * view / total);
		int barY = top + (int) ((view - barH) * (scroll / (total - view)));
		g.fill(x, barY, x + 2, barY + barH, BORDER);
	}

	private void drawPage(GuiGraphics g, int mx, int my) {
		g.fill(gx, gy, gx + gw, gy + gh, PAGE_BG);
		if (entry == null) return;
		int top = gy + 2, bottom = gy + gh - 2;
		int textW = gw - 18;
		g.enableScissor(gx, top, gx + gw, bottom);
		int y = top + 4 - (int) pageScroll;

		// Cabecera: icono grande, nombre y subtítulo.
		g.pose().pushPose();
		g.pose().translate(gx + 6, y, 0);
		g.pose().scale(2.0F, 2.0F, 1.0F);
		g.renderItem(entry.icon, 0, 0);
		g.pose().popPose();
		int hx = gx + 44;
		List<FormattedCharSequence> titleLines = font.split(Component.literal(entry.title).withStyle(s -> s.withBold(true)), gw - 70);
		int ty = y + 4;
		for (FormattedCharSequence l : titleLines) {
			g.drawString(font, l, hx, ty, ACCENT, false);
			ty += 10;
		}
		if (!entry.subtitle.isEmpty()) {
			g.drawString(font, font.plainSubstrByWidth(entry.subtitle, gw - 70), hx, ty, MUTED, false);
			ty += 10;
		}
		y = Math.max(y + 38, ty + 4);

		for (Block b : entry.blocks) {
			y = drawBlock(g, b, gx + 8, y, textW, mx, my, top, bottom);
		}
		y += 6;
		pageHeight = y + (int) pageScroll - top;
		g.disableScissor();
		pageScroll = Mth.clamp(pageScroll, 0, Math.max(0, pageHeight - (bottom - top)));
		scrollbar(g, gx + gw - 4, top, bottom, pageScroll, pageHeight);

		// Botón atrás.
		if (!history.isEmpty()) {
			int bx = gx + gw - 16, by = gy + 3;
			boolean hov = mx >= bx && mx < bx + 13 && my >= by && my < by + 12;
			g.fill(bx, by, bx + 13, by + 12, hov ? ACCENT : BORDER);
			g.drawString(font, "◀", bx + 3, by + 2, hov ? 0xFF000000 : TEXT, false);
			if (hov) hoveredText = Component.literal("Volver a " + history.peek().title);
		}
	}

	private int drawBlock(GuiGraphics g, Block b, int x, int y, int w, int mx, int my, int top, int bottom) {
		boolean inView = my >= top && my < bottom;
		switch (b) {
			case ManualPage.Heading h -> {
				y += 4;
				g.drawString(font, h.text().toUpperCase(), x, y, ACCENT, false);
				g.fill(x, y + 10, x + w, y + 11, BORDER);
				return y + 15;
			}
			case ManualPage.Text t -> {
				int indent = t.bullet() ? 8 : 0;
				List<FormattedCharSequence> lines = font.split(Component.literal(t.text()), w - indent);
				if (t.bullet()) g.drawString(font, "•", x + 1, y, ACCENT, false);
				for (FormattedCharSequence l : lines) {
					g.drawString(font, l, x + indent, y, TEXT, false);
					y += 10;
				}
				return y + 1;
			}
			case ManualPage.Stat s -> {
				int labelW = Math.min(110, w / 2);
				g.drawString(font, font.plainSubstrByWidth(s.label(), labelW - 4), x, y, MUTED, false);
				int vx = x + labelW;
				if (s.frac() >= 0) {
					int barW = Math.min(60, (w - labelW) / 3);
					g.fill(vx, y + 2, vx + barW, y + 6, BAR_BG);
					g.fill(vx, y + 2, vx + Math.max(1, Math.round(barW * Mth.clamp(s.frac(), 0, 1))), y + 6, BAR_FG);
					vx += barW + 6;
				}
				g.drawString(font, font.plainSubstrByWidth(s.value(), x + w - vx), vx, y, TEXT, false);
				return y + 11;
			}
			case ManualPage.Items it -> {
				return drawStacks(g, it.stacks(), x, y, w, mx, my, inView) + 2;
			}
			case ManualPage.Recipe r -> {
				g.drawString(font, "En: " + r.where(), x, y, MUTED, false);
				y += 10;
				int perRow = Math.max(1, (w - 40) / 18);
				int cx = x, rowsUsed = 0;
				for (int i = 0; i < r.ingredients().size(); i++) {
					if (i > 0 && i % perRow == 0) {
						cx = x;
						rowsUsed++;
					}
					stack(g, r.ingredients().get(i), cx, y + rowsUsed * 18, mx, my, inView);
					cx += 18;
				}
				int ay = y + rowsUsed * 18;
				g.drawString(font, "→", cx + 3, ay + 5, ACCENT, false);
				g.fill(cx + 15, ay - 1, cx + 33, ay + 17, BORDER);
				g.fill(cx + 16, ay, cx + 32, ay + 16, LIST_BG);
				stack(g, r.result(), cx + 16, ay, mx, my, inView);
				return ay + 21;
			}
			case ManualPage.Spacer sp -> {
				return y + sp.height();
			}
		}
	}

	private int drawStacks(GuiGraphics g, List<ItemStack> stacks, int x, int y, int w, int mx, int my, boolean inView) {
		int perRow = Math.max(1, w / 18);
		for (int i = 0; i < stacks.size(); i++) {
			stack(g, stacks.get(i), x + (i % perRow) * 18, y + (i / perRow) * 18, mx, my, inView);
		}
		return y + ((stacks.size() + perRow - 1) / perRow) * 18;
	}

	private void stack(GuiGraphics g, ItemStack s, int x, int y, int mx, int my, boolean inView) {
		Entry target = content.byKey.get(BuiltInRegistries.ITEM.getKey(s.getItem()).toString());
		boolean hov = inView && mx >= x && mx < x + 16 && my >= y && my < y + 16;
		if (target != null && target != entry) {
			g.fill(x - 1, y - 1, x + 17, y + 17, hov ? ACCENT : LINK);
			g.fill(x, y, x + 16, y + 16, PAGE_BG);
			links.add(new Link(x, y, 16, 16, target));
		}
		g.renderItem(s, x, y);
		g.renderItemDecorations(font, s, x, y);
		if (hov) hoveredStack = s;
	}

	// ------------------------------------------------------------------ entrada

	@Override
	public boolean mouseClicked(double mx, double my, int button) {
		if (button != 0) return super.mouseClicked(mx, my, button);
		// Pestañas.
		int x = px + 6;
		for (int i = 0; i < content.categories.size(); i++) {
			if (mx >= x && mx < x + 22 && my >= py + 5 && my < py + 27) {
				category = i;
				lastCategory = i;
				search = "";
				searchFocused = false;
				listScroll = 0;
				Category c = content.categories.get(i);
				if (!c.entries.isEmpty()) select(c.entries.get(0), true);
				click();
				return true;
			}
			x += 24;
		}
		// Buscador.
		if (mx >= lx && mx < lx + lw && my >= ly && my < ly + 16) {
			searchFocused = true;
			return true;
		}
		searchFocused = false;
		// Atrás.
		if (!history.isEmpty()) {
			int bx = gx + gw - 16, by = gy + 3;
			if (mx >= bx && mx < bx + 13 && my >= by && my < by + 12) {
				Entry back = history.pop();
				select(back, false);
				click();
				return true;
			}
		}
		for (Link l : links) {
			if (l.contains(mx, my)) {
				select(l.target(), true);
				click();
				return true;
			}
		}
		return super.mouseClicked(mx, my, button);
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
		if (mx >= lx && mx < lx + lw && my >= ly && my < ly + lh) {
			listScroll = Math.max(0, listScroll - scrollY * ROW);
			return true;
		}
		if (mx >= gx && mx < gx + gw && my >= gy && my < gy + gh) {
			pageScroll = Math.max(0, pageScroll - scrollY * 20);
			return true;
		}
		return super.mouseScrolled(mx, my, scrollX, scrollY);
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (searchFocused) {
			if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
				search = search.substring(0, search.length() - 1);
				listScroll = 0;
				return true;
			}
			if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
				List<Row> rows = rows();
				if (!rows.isEmpty()) select(rows.get(0).entry, true);
				return true;
			}
			if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
				if (!search.isEmpty()) {
					search = "";
				} else {
					searchFocused = false;
				}
				return true;
			}
			if (keyCode != GLFW.GLFW_KEY_ESCAPE) return true;
		}
		if (ManualClient.KEY != null && ManualClient.KEY.matches(keyCode, scanCode)) {
			onClose();
			return true;
		}
		if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !history.isEmpty()) {
			select(history.pop(), false);
			return true;
		}
		if ((modifiers & GLFW.GLFW_MOD_CONTROL) != 0 && keyCode == GLFW.GLFW_KEY_F) {
			searchFocused = true;
			return true;
		}
		if (keyCode == GLFW.GLFW_KEY_PAGE_DOWN) {
			pageScroll += gh - 20;
			return true;
		}
		if (keyCode == GLFW.GLFW_KEY_PAGE_UP) {
			pageScroll = Math.max(0, pageScroll - (gh - 20));
			return true;
		}
		return super.keyPressed(keyCode, scanCode, modifiers);
	}

	@Override
	public boolean charTyped(char c, int modifiers) {
		if (!searchFocused) {
			if (Character.isLetterOrDigit(c) && (ManualClient.KEY == null || Character.toLowerCase(c) != 'j')) {
				searchFocused = true;
			} else {
				return false;
			}
		}
		if (c >= ' ' && search.length() < 32) {
			search += c;
			listScroll = 0;
		}
		return true;
	}
}
