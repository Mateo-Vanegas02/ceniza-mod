package com.ceniza.gun;

import java.util.Set;

/**
 * Un accesorio y sus efectos (multiplicadores; 1 = sin cambio). Se generan en {@link GunCatalog}.
 * classes vacío = vale para cualquier arma que tenga esa ranura.
 */
public record AttachmentType(
	String id,
	int slot,
	float zoom,
	float aimSpread,
	float spread,
	float aimSpeed,
	float recoilVertical,
	float recoilHorizontal,
	float noise,
	float damage,
	float range,
	float magazine,
	float reload,
	float braced,
	boolean scope,
	boolean quiet,
	boolean hidesFlash,
	Set<String> classes,
	String description,
	String optic,
	int magnification,
	int laser
) {
	public static String slotName(int slot) {
		return switch (slot) {
			case GunType.SLOT_OPTIC -> "optic";
			case GunType.SLOT_MUZZLE -> "muzzle";
			case GunType.SLOT_UNDER -> "under";
			case GunType.SLOT_MAG -> "mag";
			case GunType.SLOT_SIDE -> "side";
			default -> "stock";
		};
	}

	public static String slotLabel(int slot) {
		return switch (slot) {
			case GunType.SLOT_OPTIC -> "Mira";
			case GunType.SLOT_MUZZLE -> "Bocacha";
			case GunType.SLOT_UNDER -> "Bajo cañón";
			case GunType.SLOT_MAG -> "Cargador";
			case GunType.SLOT_SIDE -> "Lateral";
			default -> "Culata";
		};
	}

	public boolean fits(GunType gun) {
		return gun.hasSlot(slot) && (classes.isEmpty() || classes.contains(gun.gunClass()));
	}
}
