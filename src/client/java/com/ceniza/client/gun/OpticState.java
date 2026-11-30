package com.ceniza.client.gun;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.ceniza.Ceniza;
import com.ceniza.client.mixin.GameRendererAccessor;
import com.ceniza.gun.GunItem;
import com.ceniza.gun.GunStats;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * Lo que el jugador ha elegido en cada tipo de óptica (retícula, color, paleta) y los efectos de pantalla de las
 * miras nocturna y térmica mientras se mira por ellas.
 */
public final class OpticState {
	/** Colores de la parte iluminada: rojo, verde, ámbar, cian, blanco. */
	private static final int[] TINTS = {0xFFFF2A1A, 0xFF3CFF4A, 0xFFFFB428, 0xFF38D8FF, 0xFFFFFFFF};
	private static final String[] TINT_NAMES = {"rojo", "verde", "ámbar", "cian", "blanco"};
	private static final String[] NV = {"nv_green", "nv_white"};
	private static final String[] NV_NAMES = {"fósforo verde", "fósforo blanco"};
	private static final int[] NV_TINTS = {0xFFB4FFB4, 0xFFEAF4FF};
	private static final String[] THERMAL = {"thermal_white", "thermal_black", "thermal_red"};
	private static final String[] THERMAL_NAMES = {"blanco caliente", "negro caliente", "rojo caliente"};
	private static final int[] THERMAL_TINTS = {0xFFFFFFFF, 0xFF101010, 0xFFFFFFFF};

	private static final Map<String, Integer> RETICLE = new HashMap<>();
	private static final Map<String, Integer> COLOR = new HashMap<>();
	private static final Map<String, ResourceLocation> TEXTURES = new HashMap<>();

	/** Modo especial activo ahora mismo: "nv", "thermal" o null. */
	private static String active;
	/** Filtro que hemos cargado nosotros en el GameRenderer (para no quitar uno ajeno). */
	private static String loaded;

	private OpticState() {
	}

	public static String reticle(String optic) {
		List<String> set = OpticReticles.SETS.getOrDefault(optic, OpticReticles.SETS.get("scope"));
		return set.get(Math.floorMod(RETICLE.getOrDefault(optic, 0), set.size()));
	}

	public static ResourceLocation texture(String reticle) {
		return TEXTURES.computeIfAbsent(reticle, r -> Ceniza.id("textures/gui/reticle/" + r + ".png"));
	}

	private static int colorIndex(String optic) {
		int def = switch (optic) {
			case "acog" -> 2;
			case "ring", "rpg" -> 0;
			default -> 0;
		};
		return COLOR.getOrDefault(optic, def);
	}

	/** Color ARGB con que se tiñe la retícula. */
	public static int tint(String optic) {
		int i = colorIndex(optic);
		return switch (optic) {
			case "nv" -> NV_TINTS[Math.floorMod(i, NV.length)];
			case "thermal" -> THERMAL_TINTS[Math.floorMod(i, THERMAL.length)];
			default -> TINTS[Math.floorMod(i, TINTS.length)];
		};
	}

	/** Filtro de pantalla que toca para la óptica (o null). */
	public static String filter(String optic) {
		int i = colorIndex(optic);
		return switch (optic) {
			case "nv" -> NV[Math.floorMod(i, NV.length)];
			case "thermal" -> THERMAL[Math.floorMod(i, THERMAL.length)];
			default -> null;
		};
	}

	public static String modeLabel(String optic) {
		int i = colorIndex(optic);
		return switch (optic) {
			case "nv" -> "VISIÓN NOCTURNA · " + NV_NAMES[Math.floorMod(i, NV.length)];
			case "thermal" -> "TÉRMICA · " + THERMAL_NAMES[Math.floorMod(i, THERMAL.length)];
			default -> OpticReticles.NAMES.getOrDefault(reticle(optic), reticle(optic));
		};
	}

	public static void cycleReticle(LocalPlayer player, String optic) {
		RETICLE.merge(optic, 1, Integer::sum);
		player.displayClientMessage(Component.literal("Retícula: " + OpticReticles.NAMES.getOrDefault(reticle(optic), reticle(optic))), true);
	}

	public static void cycleColor(LocalPlayer player, String optic) {
		COLOR.put(optic, colorIndex(optic) + 1);
		int i = colorIndex(optic);
		String txt = switch (optic) {
			case "nv" -> "Fósforo: " + NV_NAMES[Math.floorMod(i, NV.length)];
			case "thermal" -> "Paleta: " + THERMAL_NAMES[Math.floorMod(i, THERMAL.length)];
			default -> "Color de la retícula: " + TINT_NAMES[Math.floorMod(i, TINTS.length)];
		};
		player.displayClientMessage(Component.literal(txt), true);
	}

	public static boolean nightVision() {
		return "nv".equals(active);
	}

	public static boolean thermal() {
		return "thermal".equals(active);
	}

	/** Cada fotograma: decide si hay que ver por la nocturna o la térmica y carga o quita su filtro. */
	public static void frame(float partial) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		String want = null;
		String mode = null;
		if (player != null && mc.options.getCameraType().isFirstPerson()) {
			ItemStack stack = player.getMainHandItem();
			if (stack.getItem() instanceof GunItem && GunAnimations.aimEase(partial) > 0.85F) {
				GunStats stats = GunStats.of(stack);
				if (stats.fullScope() && ("nv".equals(stats.optic) || "thermal".equals(stats.optic))) {
					mode = stats.optic;
					want = filter(stats.optic);
				}
			}
		}
		active = mode;
		GameRenderer gr = mc.gameRenderer;
		PostChain current = gr.currentEffect();
		String wantId = want == null ? null : Ceniza.id("shaders/post/optic_" + want + ".json").toString();
		if (wantId != null) {
			if (current == null || !current.getName().equals(wantId)) {
				((GameRendererAccessor) gr).ceniza$loadEffect(ResourceLocation.parse(wantId));
				loaded = wantId;
			}
		} else if (loaded != null) {
			if (current != null && current.getName().equals(loaded)) {
				gr.shutdownEffect();
			}
			loaded = null;
		}
	}
}
