package com.ceniza.gun;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.ItemStack;

/** Estadísticas efectivas de un arma concreta: las base de su tipo modificadas por sus accesorios. */
public final class GunStats {
	public final GunType type;
	public final List<AttachmentType> attachments = new ArrayList<>();
	public int magazine;
	public float damage;
	public double range;
	public float recoilVertical;
	public float recoilHorizontal;
	public float hipSpread;
	public float aimSpread;
	public float zoom;
	public float aimSpeed = 1.0F;
	public double noise;
	public int reloadTicks;
	public float braced = 1.0F;
	public boolean scope;
	public boolean quiet;
	public boolean flash = true;
	/** Estado del arma (0..1). Por debajo de 0,5 empeora todo. */
	public float condition = 1.0F;
	/** Penalización por desgaste (0 = perfecta, 1 = destrozada); empieza bajo el 50 %. */
	public float wear;
	/** Aumentos de la mira montada o integrada (0 = sin visor). */
	public int scopeMagnification;
	/**
	 * Tipo de óptica: "reflex", "holo" (sin pantalla completa), "acog", "scope", "nv", "thermal",
	 * "ring" (1,5-2x del bullpup), "rpg" (PGO del lanzacohetes) o null si solo hay alza y punto.
	 */
	public String optic;
	/** Puntero lateral: 0 nada, 1 rojo, 2 verde, 3 infrarrojo. */
	public int laser;
	/** El puntero está encendido. */
	public boolean laserOn;

	private GunStats(GunType type) {
		this.type = type;
		magazine = type.magazine();
		damage = type.damage();
		range = type.range();
		recoilVertical = type.recoilVertical();
		recoilHorizontal = type.recoilHorizontal();
		hipSpread = type.hipSpread();
		aimSpread = type.aimSpread();
		zoom = type.aimZoom();
		noise = type.noiseRadius();
		reloadTicks = type.reloadTicks();
	}

	/** Balanceo de la mira (multiplicador del jugador; 1 sin jugador). */
	public float aimSway = 1.0F;

	/** Como {@link #of(ItemStack)} pero con los modificadores del jugador (PlayerGunModifiers). */
	public static GunStats of(ItemStack stack, net.minecraft.world.entity.player.Player player) {
		GunStats s = of(stack);
		if (player == null || PlayerGunModifiers.REGISTRY.isEmpty()) {
			return s;
		}
		float rec = PlayerGunModifiers.recoil(player);
		s.recoilVertical *= rec;
		s.recoilHorizontal *= rec;
		float sp = PlayerGunModifiers.spread(player);
		s.hipSpread *= sp;
		s.aimSpread *= sp;
		s.reloadTicks = Math.max(2, Math.round(s.reloadTicks * PlayerGunModifiers.reloadTime(player)));
		s.aimSway = PlayerGunModifiers.aimSway(player);
		return s;
	}

	public static GunStats of(ItemStack stack) {
		GunItem gun = (GunItem) stack.getItem();
		GunStats s = new GunStats(gun.type());
		GunAttachments att = stack.getOrDefault(ModComponents.ATTACHMENTS, GunAttachments.EMPTY);
		float magMult = 1.0F, reloadMult = 1.0F;
		for (String id : att.bySlot().values()) {
			AttachmentType a = GunCatalog.attachment(id);
			if (a == null) {
				continue;
			}
			s.attachments.add(a);
			s.zoom = Math.min(s.zoom, a.zoom());
			s.aimSpread *= a.aimSpread();
			// El láser solo ayuda encendido.
			if (a.laser() == 0 || stack.getOrDefault(ModComponents.LASER_ON, Boolean.TRUE)) s.hipSpread *= a.spread();
			s.aimSpeed *= a.aimSpeed();
			s.recoilVertical *= a.recoilVertical();
			s.recoilHorizontal *= a.recoilHorizontal();
			s.noise *= a.noise();
			s.damage *= a.damage();
			s.range *= a.range();
			magMult *= a.magazine();
			reloadMult *= a.reload();
			s.braced *= a.braced();
			s.scope |= a.scope();
			s.quiet |= a.quiet();
			s.flash &= !a.hidesFlash() && !a.quiet();
		}
		if (s.type.nativeScope() > 0) {
			int n = s.type.nativeScope();
			s.scope = true;
			s.scopeMagnification = n;
			s.optic = switch (s.type.id()) {
				case "bullpup_556" -> "ring";
				case "rocket_launcher" -> "rpg";
				default -> "scope";
			};
			s.zoom = Math.min(s.zoom, zoomFor(n));
			s.aimSpread *= n >= 8 ? 0.3F : n >= 4 ? 0.45F : 0.6F;
		}
		for (AttachmentType a : s.attachments) {
			if (!a.optic().isEmpty()) {
				s.optic = a.optic();
				s.scopeMagnification = a.scope() ? a.magnification() : 0;
			}
			if (a.laser() > 0) s.laser = a.laser();
		}
		s.laserOn = s.laser > 0 && stack.getOrDefault(ModComponents.LASER_ON, Boolean.TRUE);
		// Armas que traen de serie un punto rojo en el modelo.
		if (s.optic == null && (s.type.id().equals("pdw_57") || s.type.id().equals("drum_grenade_launcher"))) {
			s.optic = "reflex";
		}
		// Desgaste: hasta el 50 % no se nota; por debajo baja el daño, el alcance y sube la dispersión y el retroceso.
		s.condition = GunItem.condition(stack);
		s.wear = Math.max(0.0F, (0.5F - s.condition) / 0.5F);
		if (s.wear > 0) {
			s.damage *= 1.0F - 0.4F * s.wear;
			s.range *= 1.0F - 0.25F * s.wear;
			s.hipSpread *= 1.0F + 1.0F * s.wear;
			s.aimSpread *= 1.0F + 2.0F * s.wear;
			s.recoilVertical *= 1.0F + 0.3F * s.wear;
			s.recoilHorizontal *= 1.0F + 0.5F * s.wear;
			reloadMult *= 1.0F + 0.3F * s.wear;
		}
		if (s.type.gunClass().equals("esc")) {
			// En escopetas el choke también cierra el cono "apuntando".
			s.aimSpread = Math.min(s.aimSpread, s.hipSpread);
		}
		s.magazine = Math.max(1, Math.round(s.type.magazine() * magMult));
		s.reloadTicks = Math.max(2, Math.round(s.type.reloadTicks() * reloadMult));
		return s;
	}

	/** Factor de FOV para unos aumentos dados (1/aumentos aproximado, suavizado para Minecraft). */
	public static float zoomFor(int magnification) {
		return switch (magnification) {
			case 0, 1 -> 0.85F;
			case 2 -> 0.55F;
			case 3 -> 0.4F;
			case 4, 5, 6 -> 0.3F;
			default -> 0.14F;
		};
	}

	/** true si la óptica ocupa toda la pantalla al apuntar (visor con tubo). */
	public boolean fullScope() {
		return scope && optic != null && !optic.equals("reflex") && !optic.equals("holo");
	}
}
