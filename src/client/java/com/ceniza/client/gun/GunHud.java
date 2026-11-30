package com.ceniza.client.gun;

import com.ceniza.Ceniza;
import com.ceniza.gun.AttachmentType;
import com.ceniza.gun.GunItem;
import com.ceniza.gun.GunStats;
import com.ceniza.gun.GunType;
import com.ceniza.gun.ModGuns;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * Interfaz del arma: visor de las miras telescópicas (con marcas de caída de bala), retícula de punto rojo y
 * holográfica, contador de munición, estado del arma, barras de recarga/mantenimiento/tensado y marcador de impacto.
 */
public final class GunHud {
	private static final ResourceLocation FRAME = Ceniza.id("textures/gui/scope_frame.png");
	private static final ResourceLocation NOISE = Ceniza.id("textures/gui/optic_noise.png");

	private static int hitTicks;
	private static int hitKind;

	private GunHud() {
	}

	public static void register() {
		HudRenderCallback.EVENT.register(GunHud::render);
	}

	/** Llega del servidor: el disparo ha acertado. */
	public static void onHit(int kind) {
		hitTicks = kind == 2 ? 10 : 6;
		hitKind = kind;
	}

	static void tick() {
		if (hitTicks > 0) hitTicks--;
	}

	private static void render(GuiGraphics g, DeltaTracker delta) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || mc.options.hideGui || player.isSpectator()) {
			return;
		}
		ItemStack stack = player.getMainHandItem();
		if (!(stack.getItem() instanceof GunItem gun)) {
			return;
		}
		float partial = delta.getGameTimeDeltaPartialTick(true);
		GunType type = gun.type();
		GunStats stats = GunStats.of(stack);
		Font font = mc.font;
		int w = g.guiWidth();
		int h = g.guiHeight();
		float ease = GunAnimations.aimEase(partial);

		if (GunAnimations.scoped(player, partial)) {
			scope(g, mc, type, stats, w, h, ease);
		} else if (stats.optic != null && !stats.fullScope() && ease > 0.75F) {
			// Punto rojo / holográfica: la retícula flota sobre la escena, teñida del color elegido.
			RenderSystem.enableBlend();
			int size = stats.optic.equals("holo") ? 52 : 40;
			float a = Mth.clamp((ease - 0.75F) * 4.0F, 0.0F, 1.0F);
			int tint = OpticState.tint(stats.optic);
			int ox = Math.round(Recoil.swayX * 6.0F), oy = Math.round(Recoil.swayY * 6.0F);
			g.setColor(((tint >> 16) & 255) / 255.0F, ((tint >> 8) & 255) / 255.0F, (tint & 255) / 255.0F, a);
			g.blit(OpticState.texture(OpticState.reticle(stats.optic)), w / 2 - size / 2 + ox, h / 2 - size / 2 + oy, size, size, 0, 0, 256, 256, 256, 256);
			g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
			RenderSystem.disableBlend();
		}

		hitMarker(g, w, h);
		boolean bow = type.isDrawn() && type.projectile() == GunType.Projectile.ARROW;

		// ---- panel inferior derecho
		int loaded = GunItem.loadedAmmo(stack);
		int reserve = 0;
		for (ItemStack s : player.getInventory().items) {
			if (s.is(type.ammo())) reserve += s.getCount() * type.roundsPerItem();
		}
		int right = w - 10;
		int base = h - 40;
		String big = bow ? Integer.toString(reserve) : Integer.toString(loaded);
		String small = bow ? " flechas" : " / " + (player.getAbilities().instabuild ? "∞" : reserve);
		int color = bow ? 0xFFF2F2F2 : loaded == 0 ? 0xFFE05555 : loaded <= stats.magazine / 4 ? 0xFFE0A040 : 0xFFF2F2F2;
		int smallW = font.width(small);
		g.drawString(font, small, right - smallW, base + 8, 0xFFB0B0B0, true);
		g.pose().pushPose();
		g.pose().translate(right - smallW - font.width(big) * 2, base, 0);
		g.pose().scale(2.0F, 2.0F, 1.0F);
		g.drawString(font, big, 0, 0, color, true);
		g.pose().popPose();

		Component name = stack.getHoverName();
		StringBuilder line = new StringBuilder(bow ? "ARCO" : GunItem.modeName(type, gun.fireMode(stack)));
		if (stats.scopeMagnification > 0) line.append(" · ").append(stats.scopeMagnification).append("x");
		if ("nv".equals(stats.optic)) line.append(" · NV");
		if ("thermal".equals(stats.optic)) line.append(" · TERM");
		if (stats.laser > 0) line.append(stats.laserOn ? (stats.laser == 3 ? " · IR" : " · LÁSER") : " · láser off");
		for (AttachmentType a : stats.attachments) {
			if (a.quiet()) line.append(" · SIL");
		}
		g.drawString(font, name, right - font.width(name), base - 22, 0xFFD9A441, true);
		g.drawString(font, line.toString(), right - font.width(line.toString()), base - 11, 0xFF9A9A9A, true);

		// Estado del arma: barra fina bajo el contador.
		int barW = 52;
		int bx = right - barW;
		int by = base + 20;
		int cond = condColor(stats.condition);
		g.fill(bx - 1, by - 1, right + 1, by + 3, 0x90000000);
		g.fill(bx, by, bx + Math.round(barW * stats.condition), by + 2, cond);
		String ctext = Math.round(stats.condition * 100) + " %";
		g.drawString(font, ctext, bx - font.width(ctext) - 4, by - 3, cond, true);

		// ---- avisos en el centro
		int cy = h / 2 + 16;
		float cd = player.getCooldowns().getCooldownPercent(gun, partial);
		if (ClientGunHandler.maintainStart >= 0 && cd > 0.0F) {
			bar(g, font, w, cy, "MANTENIMIENTO", 1.0F - cd, 0xFF6FBF73);
			return;
		}
		if (type.spinUpTicks() > 0 && ClientGunHandler.spin > 0 && ClientGunHandler.spin < type.spinUpTicks()) {
			bar(g, font, w, cy, "GIRANDO", ClientGunHandler.spin / (float) type.spinUpTicks(), 0xFFE0A040);
			return;
		}
		if (GunItem.jammed(stack)) {
			center(g, font, w, cy, "¡ENCASQUILLADA! · pulsa R", 0xFFE05555);
			return;
		}
		if (stats.condition <= 0.0F) {
			center(g, font, w, cy, "Arma inservible · V para mantenimiento", 0xFFE05555);
			return;
		}
		if (cd > 0.0F) {
			bar(g, font, w, cy, "RECARGANDO", 1.0F - cd, 0xFFD9A441);
			return;
		}
		if (type.isDrawn()) {
			int t = GunItem.drawTime(player, stack);
			float drawn = Math.min(1.0F, (t + partial) / type.drawTicks());
			if (bow && t > 0) {
				bar(g, font, w, cy, drawn >= 1.0F ? "¡TENSO! suelta para disparar" : "TENSANDO", drawn, drawn >= 1.0F ? 0xFF7FD77F : 0xFFE0C060);
				return;
			}
			if (!bow) {
				if (GunItem.cranking(player, stack)) {
					bar(g, font, w, cy, "TENSANDO LA BALLESTA", drawn, 0xFFE0C060);
					return;
				}
				if (!GunItem.cocked(stack) && loaded > 0) {
					center(g, font, w, cy, "Mantén clic derecho para tensar", 0xFFE0C060);
					return;
				}
			}
		}
		if (!bow && loaded == 0) {
			center(g, font, w, cy, "Pulsa R para recargar", 0xFFE05555);
		} else if (type.needsBrace() && !player.isCrouching()) {
			center(g, font, w, cy, "Agáchate para afianzar el arma", 0xFFE0A040);
		} else if (stats.condition < 0.5F && hasKit(player)) {
			center(g, font, w, cy, "Arma desgastada · pulsa V para mantenimiento", 0xFFE0A040);
		}
	}

	private static boolean hasKit(LocalPlayer player) {
		return player.getInventory().hasAnyMatching(s -> s.is(ModGuns.CLEANING_KIT));
	}

	private static int condColor(float c) {
		if (c >= 0.75F) return 0xFF7FD77F;
		if (c >= 0.5F) return 0xFFE0C060;
		return 0xFFE05555;
	}

	/** Visor a pantalla completa, con balanceo y marcas de caída para la distancia. */
	private static void scope(GuiGraphics g, Minecraft mc, GunType type, GunStats stats, int w, int h, float ease) {
		int size = Math.min(w, h);
		int ox = Math.round(Recoil.swayX * size * 0.02F);
		int oy = Math.round(Recoil.swayY * size * 0.02F);
		int x0 = (w - size) / 2 + ox, y0 = (h - size) / 2 + oy;
		g.fill(0, 0, x0, h, 0xFF000000);
		g.fill(x0 + size, 0, w, h, 0xFF000000);
		g.fill(x0, 0, x0 + size, y0, 0xFF000000);
		g.fill(x0, y0 + size, x0 + size, h, 0xFF000000);
		String optic = stats.optic == null ? "scope" : stats.optic;
		String reticle = OpticState.reticle(optic);
		int tint = OpticState.tint(optic);
		boolean special = optic.equals("nv") || optic.equals("thermal");
		RenderSystem.enableBlend();
		if (special) {
			// grano del intensificador / del sensor: cambia cada fotograma
			float nr = ((tint >> 16) & 255) / 255.0F, ng = ((tint >> 8) & 255) / 255.0F, nb = (tint & 255) / 255.0F;
			g.setColor(optic.equals("thermal") ? 1.0F : nr, optic.equals("thermal") ? 1.0F : ng, optic.equals("thermal") ? 1.0F : nb, optic.equals("nv") ? 0.5F : 0.25F);
			int u = (int) (Math.random() * 64), v = (int) (Math.random() * 64);
			g.blit(NOISE, x0, y0, size, size, u, v, 64, 64, 128, 128);
		}
		g.setColor(((tint >> 16) & 255) / 255.0F, ((tint >> 8) & 255) / 255.0F, (tint & 255) / 255.0F, 1.0F);
		g.blit(OpticState.texture(reticle), x0, y0, size, size, 0, 0, 512, 512, 512, 512);
		g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
		g.blit(FRAME, x0, y0, size, size, 0, 0, 512, 512, 512, 512);
		RenderSystem.disableBlend();
		// Rótulo del modo, en la parte baja del tubo.
		String label = OpticState.modeLabel(optic) + (stats.scopeMagnification > 0 ? " · " + stats.scopeMagnification + "x" : "");
		g.pose().pushPose();
		g.pose().translate(x0 + size / 2.0F - mc.font.width(label) * 0.375F, y0 + size * 0.86F, 0);
		g.pose().scale(0.75F, 0.75F, 1.0F);
		g.drawString(mc.font, label, 0, 0, special ? (tint | 0xFF000000) : 0xFFB8B8B8, true);
		g.pose().popPose();
		if (OpticReticles.HAS_BDC.contains(reticle)) {
			return;
		}
		if (type.projectile() != GunType.Projectile.BULLET) {
			return;
		}
		// Marcas de caída: cuánto queda la bala por debajo de la línea de mira a cada distancia.
		double fov = mc.options.fov().get() * Mth.lerp(ease, 1.0F, stats.zoom);
		double ppr = (h / 2.0) / Math.tan(Math.toRadians(fov) / 2.0);
		double v = Math.max(4.0, type.velocity());
		double gr = GunType.BULLET_GRAVITY;
		double zero = Math.min(type.zeroDistance(), stats.range);
		double lift = 0.5 * gr * (zero / v) * (zero / v) / zero;
		int cx = w / 2 + ox;
		int cy = h / 2 + oy;
		int step = stats.range > 220 ? 100 : 50;
		int markColor = special ? (tint | 0xFF000000) : 0xFF101010;
		for (int d = step; d <= stats.range && d <= 500; d += step) {
			if (d == zero) continue;
			double t = d / v;
			double y = lift * d - 0.5 * gr * t * t; // positivo = por encima de la línea de mira
			int px = (int) Math.round(-Math.atan2(y, d) * ppr);
			if (Math.abs(px) < 4 || Math.abs(px) > size * 0.42) continue;
			int len = Math.max(3, 14 - d / 40);
			g.fill(cx - len, cy + px, cx + len + 1, cy + px + 1, markColor);
			g.pose().pushPose();
			g.pose().translate(cx + len + 3, cy + px - 2, 0);
			g.pose().scale(0.5F, 0.5F, 1.0F);
			g.drawString(mc.font, Integer.toString(d), 0, 0, markColor, false);
			g.pose().popPose();
		}
	}

	private static void hitMarker(GuiGraphics g, int w, int h) {
		if (hitTicks <= 0) {
			return;
		}
		int col = hitKind == 2 ? 0xFFE04040 : hitKind == 1 ? 0xFFFFD040 : 0xFFF0F0F0;
		int cx = w / 2, cy = h / 2;
		for (int i = 3; i <= 6; i++) {
			g.fill(cx - i, cy - i, cx - i + 1, cy - i + 1, col);
			g.fill(cx + i, cy - i, cx + i + 1, cy - i + 1, col);
			g.fill(cx - i, cy + i, cx - i + 1, cy + i + 1, col);
			g.fill(cx + i, cy + i, cx + i + 1, cy + i + 1, col);
		}
	}

	private static void center(GuiGraphics g, Font font, int w, int y, String txt, int color) {
		g.drawString(font, txt, w / 2 - font.width(txt) / 2, y, color, true);
	}

	private static void bar(GuiGraphics g, Font font, int w, int y, String txt, float progress, int color) {
		int barW = 70;
		int x = w / 2 - barW / 2;
		g.drawString(font, txt, w / 2 - font.width(txt) / 2, y, 0xFFE8E8E8, true);
		g.fill(x - 1, y + 10, x + barW + 1, y + 14, 0x90000000);
		g.fill(x, y + 11, x + Math.round(barW * Mth.clamp(progress, 0.0F, 1.0F)), y + 13, color);
	}
}
