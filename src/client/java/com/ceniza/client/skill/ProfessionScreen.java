package com.ceniza.client.skill;

import com.ceniza.skill.Profession;
import com.ceniza.skill.SkillNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.EnumMap;
import java.util.Map;

/** "¿Qué hacías antes de la plaga?": se elige una vez y da nivel 2 en la rama de esa profesión. */
public class ProfessionScreen extends Screen {
	private static final Map<Profession, Item> ICONS = new EnumMap<>(Profession.class);

	static {
		ICONS.put(Profession.SOLDIER, Items.IRON_HELMET);
		ICONS.put(Profession.MECHANIC, Items.PISTON);
		ICONS.put(Profession.BIOLOGIST, Items.BREWING_STAND);
		ICONS.put(Profession.MINER, Items.TNT);
		ICONS.put(Profession.PARAMEDIC, Items.GOLDEN_APPLE);
		ICONS.put(Profession.HUNTER, Items.BOW);
	}

	private int px, py, pw, ph, cardW, cardH;
	private Profession selected;

	public ProfessionScreen() {
		super(Component.literal("Antes de la plaga"));
	}

	@Override
	protected void init() {
		pw = Math.min(width - 12, 400);
		ph = Math.min(height - 12, 220);
		px = (width - pw) / 2;
		py = (height - ph) / 2;
		cardW = (pw - 24) / 3;
		cardH = (ph - 80) / 2;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private int cardX(int i) {
		return px + 8 + (i % 3) * (cardW + 4);
	}

	private int cardY(int i) {
		return py + 34 + (i / 3) * (cardH + 4);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		super.render(g, mouseX, mouseY, partialTick);
		g.fill(px - 1, py - 1, px + pw + 1, py + ph + 1, 0xFF3A4034);
		g.fill(px, py, px + pw, py + ph, 0xF0121410);
		g.drawCenteredString(font, "¿Qué hacías antes de la plaga?", px + pw / 2, py + 8, 0xFFFFD54F);
		g.drawCenteredString(font, "Empiezas con nivel 2 en su rama. Solo se elige una vez.", px + pw / 2, py + 20, 0xFF8C8A7E);
		Profession[] all = Profession.values();
		for (int i = 0; i < all.length; i++) {
			Profession p = all[i];
			int x = cardX(i), y = cardY(i);
			boolean hov = mouseX >= x && mouseX < x + cardW && mouseY >= y && mouseY < y + cardH;
			boolean sel = p == selected;
			int col = 0xFF000000 | p.branch.color;
			g.fill(x - 1, y - 1, x + cardW + 1, y + cardH + 1, sel ? 0xFFFFD54F : hov ? col : 0xFF3A4034);
			g.fill(x, y, x + cardW, y + cardH, sel || hov ? 0xFF22261E : 0xFF1B1E18);
			g.renderItem(new ItemStack(ICONS.get(p)), x + 4, y + 4);
			g.drawString(font, p.title, x + 24, y + 4, col, false);
			g.drawString(font, font.plainSubstrByWidth(p.branch.title + " nv 2", cardW - 26), x + 24, y + 13, 0xFF8C8A7E, false);
			int ly = y + 25;
			for (FormattedCharSequence line : font.split(Component.literal(p.blurb), cardW - 8)) {
				if (ly > y + cardH - 9) break;
				g.drawString(font, line, x + 4, ly, 0xFFC8C4B4, false);
				ly += 9;
			}
		}
		// botones
		int by = py + ph - 30;
		button(g, px + 8, by, (pw - 20) / 2, "Sin profesión", mouseX, mouseY, 0xFF8C8A7E);
		button(g, px + 12 + (pw - 20) / 2, by, (pw - 20) / 2, selected == null ? "Elige una carta" : "Empezar como " + selected.title.toLowerCase(),
			mouseX, mouseY, selected == null ? 0xFF5A5A50 : 0xFFFFD54F);
		g.drawCenteredString(font, "Puedes cerrar con Esc y elegir más tarde desde el árbol (tecla P).", px + pw / 2, py + ph - 12, 0xFF6C6A60);
	}

	private void button(GuiGraphics g, int x, int y, int w, String text, int mx, int my, int color) {
		boolean hov = mx >= x && mx < x + w && my >= y && my < y + 14;
		g.fill(x, y, x + w, y + 14, hov ? color : 0xFF1B1E18);
		g.fill(x, y + 13, x + w, y + 14, color);
		g.drawCenteredString(font, font.plainSubstrByWidth(text, w - 4), x + w / 2, y + 3, hov ? 0xFF000000 : color);
	}

	@Override
	public boolean mouseClicked(double mx, double my, int button) {
		Profession[] all = Profession.values();
		for (int i = 0; i < all.length; i++) {
			int x = cardX(i), y = cardY(i);
			if (mx >= x && mx < x + cardW && my >= y && my < y + cardH) {
				selected = all[i];
				return true;
			}
		}
		int by = py + ph - 30;
		int bw = (pw - 20) / 2;
		if (my >= by && my < by + 14) {
			if (mx >= px + 8 && mx < px + 8 + bw) {
				choose("");
				return true;
			}
			if (selected != null && mx >= px + 12 + bw && mx < px + 12 + 2 * bw) {
				choose(selected.id);
				return true;
			}
		}
		return super.mouseClicked(mx, my, button);
	}

	private void choose(String id) {
		ClientPlayNetworking.send(new SkillNetworking.ChooseProfessionPayload(id));
		onClose();
	}
}
