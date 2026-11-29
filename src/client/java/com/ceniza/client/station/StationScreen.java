package com.ceniza.client.station;

import java.util.ArrayList;
import java.util.List;

import com.ceniza.station.Station;
import com.ceniza.station.StationMenu;
import com.ceniza.station.StationRecipe;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Interfaz de las mesas, dibujada sin textura: lista de recetas (clic = elegir y colocar ingredientes),
 * huecos, flecha y resultado, y debajo lo que pide la receta elegida.
 */
public class StationScreen extends AbstractContainerScreen<StationMenu> {
	private static final int LIST_X = 8, LIST_Y = 18, COLS = 4, ROWS = 4, CELL = 18;
	private static final int BG = 0xFFC6C6C6, DARK = 0xFF373737, LIGHT = 0xFFFFFFFF, SLOT = 0xFF8B8B8B;
	private int scroll;

	public StationScreen(StationMenu menu, Inventory inv, Component title) {
		super(menu, inv, title);
		imageWidth = 248;
		imageHeight = 186;
		inventoryLabelX = StationMenu.INV_X;
		inventoryLabelY = StationMenu.INV_Y - 11;
	}

	private int accent() {
		return switch (menu.station) {
			case LATHE -> 0xFF5A6B7A;
			case GUNSMITH_BENCH -> 0xFF7A5A3A;
			case RELOADING_PRESS -> 0xFF8A6A2A;
		};
	}

	@Override
	protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
		int x = leftPos, y = topPos;
		// Marco estilo Minecraft.
		g.fill(x, y, x + imageWidth, y + imageHeight, DARK);
		g.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, LIGHT);
		g.fill(x + 2, y + 2, x + imageWidth - 1, y + imageHeight - 1, 0xFF555555);
		g.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, BG);
		g.fill(x + 2, y + 2, x + imageWidth - 2, y + 4, accent());

		// Panel de recetas.
		inset(g, x + LIST_X - 1, y + LIST_Y - 1, COLS * CELL + 2, ROWS * CELL + 2);
		g.fill(x + LIST_X, y + LIST_Y, x + LIST_X + COLS * CELL, y + LIST_Y + ROWS * CELL, 0xFF6F6F6F);
		// Barra de desplazamiento.
		int sbX = x + LIST_X + COLS * CELL + 3;
		inset(g, sbX, y + LIST_Y - 1, 7, ROWS * CELL + 2);
		int maxScroll = maxScroll();
		int knobH = 15;
		int knobY = y + LIST_Y + (maxScroll == 0 ? 0 : (ROWS * CELL - knobH) * scroll / maxScroll);
		g.fill(sbX + 1, knobY, sbX + 6, knobY + knobH, maxScroll == 0 ? 0xFF9A9A9A : 0xFFE0E0E0);

		// Huecos.
		for (Slot s : menu.slots) {
			slotBg(g, x + s.x - 1, y + s.y - 1, s.index == StationMenu.RESULT);
		}
		// Flecha.
		int ax = x + 162, ay = y + 39;
		g.fill(ax, ay, ax + 22, ay + 2, 0xFF8B8B8B);
		for (int i = 0; i < 5; i++) g.fill(ax + 22 + i, ay - 4 + i, ax + 23 + i, ay + 6 - i, 0xFF8B8B8B);

		// Recetas.
		List<StationRecipe> recipes = menu.recipes;
		for (int i = 0; i < COLS * ROWS; i++) {
			int idx = scroll * COLS + i;
			if (idx >= recipes.size()) break;
			int cx = x + LIST_X + (i % COLS) * CELL, cy = y + LIST_Y + (i / COLS) * CELL;
			boolean sel = idx == menu.selectedIndex();
			boolean hover = mouseX >= cx && mouseX < cx + CELL && mouseY >= cy && mouseY < cy + CELL;
			g.fill(cx, cy, cx + CELL, cy + CELL, sel ? 0xFF3C7A3C : hover ? 0xFF9A9A9A : 0xFF8B8B8B);
			g.fill(cx + 1, cy + 1, cx + CELL - 1, cy + CELL - 1, sel ? 0xFF5FAF5F : hover ? 0xFFB5B5B5 : 0xFFA0A0A0);
			ItemStack res = recipes.get(idx).result();
			g.renderItem(res, cx + 1, cy + 1);
			g.renderItemDecorations(font, res, cx + 1, cy + 1);
		}

		// Ingredientes de la receta elegida (rojo si faltan).
		StationRecipe r = menu.selectedRecipe();
		if (r != null && !menu.isAttachMode()) {
			int ix = x + StationMenu.INPUT_X, iy = y + 72;
			for (StationRecipe.Ingredient ing : r.ingredients()) {
				ItemStack st = new ItemStack(ing.item(), ing.count());
				int have = haveInInputs(ing) + haveInInventory(ing);
				g.fill(ix - 1, iy - 1, ix + 17, iy + 17, have >= ing.count() ? 0x403C7A3C : 0x60B03030);
				g.renderItem(st, ix, iy);
				g.renderItemDecorations(font, st, ix, iy);
				ix += 19;
			}
		}
	}

	private int haveInInputs(StationRecipe.Ingredient ing) {
		int c = 0;
		for (int i = 0; i < StationMenu.INPUTS; i++) {
			ItemStack s = menu.slots.get(i).getItem();
			if (s.is(ing.item())) c += s.getCount();
		}
		return c;
	}

	private int haveInInventory(StationRecipe.Ingredient ing) {
		int c = 0;
		for (ItemStack s : minecraft.player.getInventory().items) {
			if (s.is(ing.item())) c += s.getCount();
		}
		return c;
	}

	private void inset(GuiGraphics g, int x, int y, int w, int h) {
		g.fill(x, y, x + w, y + h, LIGHT);
		g.fill(x, y, x + w - 1, y + h - 1, DARK);
		g.fill(x + 1, y + 1, x + w - 1, y + h - 1, SLOT);
	}

	private void slotBg(GuiGraphics g, int x, int y, boolean big) {
		if (big) {
			inset(g, x - 4, y - 4, 26, 26);
		} else {
			inset(g, x, y, 18, 18);
		}
	}

	@Override
	protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
		g.drawString(font, title, 8, 6, 0xFF404040, false);
		g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xFF404040, false);
		String hint = "Elige una receta";
		if (menu.station == Station.GUNSMITH_BENCH) {
			hint = switch (menu.benchMode()) {
				case StationMenu.MODE_ATTACH -> "Montar accesorios";
				case StationMenu.MODE_DETACH -> "Desmontar accesorios";
				case StationMenu.MODE_MAINTAIN -> "Mantenimiento: estado al 100 %";
				case StationMenu.MODE_STRIP -> "Despiezar el arma";
				default -> "Arma + accesorio / kit / sola";
			};
		}
		g.drawString(font, hint, StationMenu.INPUT_X, 14, 0xFF606060, false);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
		super.render(g, mouseX, mouseY, partial);
		int idx = recipeAt(mouseX, mouseY);
		if (idx >= 0) {
			StationRecipe r = menu.recipes.get(idx);
			List<Component> lines = new ArrayList<>();
			ItemStack res = r.result();
			lines.add(res.getHoverName().copy().withStyle(ChatFormatting.GOLD).append(r.count() > 1 ? " ×" + r.count() : ""));
			lines.add(Component.literal("Necesitas:").withStyle(ChatFormatting.GRAY));
			for (StationRecipe.Ingredient ing : r.ingredients()) {
				boolean ok = haveInInputs(ing) + haveInInventory(ing) >= ing.count();
				lines.add(Component.literal(" " + ing.count() + "× ").append(new ItemStack(ing.item()).getHoverName())
					.withStyle(ok ? ChatFormatting.GREEN : ChatFormatting.RED));
			}
			lines.add(Component.literal("Clic: elegir y colocar").withStyle(ChatFormatting.DARK_GRAY));
			g.renderComponentTooltip(font, lines, mouseX, mouseY);
		} else {
			renderTooltip(g, mouseX, mouseY);
		}
	}

	private int recipeAt(double mx, double my) {
		int rx = (int) mx - leftPos - LIST_X, ry = (int) my - topPos - LIST_Y;
		if (rx < 0 || ry < 0 || rx >= COLS * CELL || ry >= ROWS * CELL) return -1;
		int idx = (scroll + ry / CELL) * COLS + rx / CELL;
		return idx < menu.recipes.size() ? idx : -1;
	}

	private int maxScroll() {
		return Math.max(0, (menu.recipes.size() + COLS - 1) / COLS - ROWS);
	}

	@Override
	public boolean mouseClicked(double mx, double my, int button) {
		int idx = recipeAt(mx, my);
		if (idx >= 0 && button == 0) {
			minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
				net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F));
			minecraft.gameMode.handleInventoryButtonClick(menu.containerId, idx);
			return true;
		}
		return super.mouseClicked(mx, my, button);
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double dx, double dy) {
		if (maxScroll() > 0) {
			scroll = Mth.clamp(scroll - (int) Math.signum(dy), 0, maxScroll());
			return true;
		}
		return super.mouseScrolled(mx, my, dx, dy);
	}
}
