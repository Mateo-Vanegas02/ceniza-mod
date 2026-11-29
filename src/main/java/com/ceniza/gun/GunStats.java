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
	/** Mira de punto/holográfica montada: "red_dot", "holo_sight" o null. */
	public String reflexSight;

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
			s.hipSpread *= a.spread();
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
			s.scope = true;
			s.scopeMagnification = s.type.nativeScope();
			s.zoom = Math.min(s.zoom, s.type.nativeScope() >= 8 ? 0.14F : 0.3F);
			s.aimSpread *= s.type.nativeScope() >= 8 ? 0.3F : 0.45F;
		}
		for (AttachmentType a : s.attachments) {
			if (a.id().equals("scope_8x")) s.scopeMagnification = 8;
			else if (a.id().equals("scope_4x")) s.scopeMagnification = 4;
			else if (a.id().equals("red_dot") || a.id().equals("holo_sight")) s.reflexSight = a.id();
		}
		// Armas que traen de serie un punto rojo en el modelo.
		if (s.reflexSight == null && s.scopeMagnification == 0
			&& (s.type.id().equals("pdw_57") || s.type.id().equals("drum_grenade_launcher") || s.type.id().equals("bullpup_556"))) {
			s.reflexSight = "red_dot";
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
}
