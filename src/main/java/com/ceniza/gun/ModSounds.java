package com.ceniza.gun;

import java.util.HashMap;
import java.util.Map;

import com.ceniza.Ceniza;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {
	/** Familias de disparo; cada arma usa una (GunType.soundFamily). */
	public static final String[] FAMILIES = {
		"nail", "pipe", "small", "pistol", "pistol_heavy", "magnum", "flare", "smg", "shotgun", "rifle",
		"rifle_light", "rifle_heavy", "sniper", "fifty", "minigun", "crossbow", "bow", "launcher", "rocket",
		"flame", "harpoon"
	};
	private static final Map<String, SoundEvent> SHOTS = new HashMap<>();

	static {
		for (String f : FAMILIES) {
			SHOTS.put(f, register("gun." + f + "_shot"));
		}
	}

	public static final SoundEvent SUPPRESSED_LIGHT = register("gun.suppressed_light");
	public static final SoundEvent SUPPRESSED_HEAVY = register("gun.suppressed_heavy");
	public static final SoundEvent MAG_OUT = register("gun.mag_out");
	public static final SoundEvent MAG_IN = register("gun.mag_in");
	public static final SoundEvent SHELL_INSERT = register("gun.shell_insert");
	public static final SoundEvent SHOTGUN_PUMP = register("gun.shotgun_pump");
	public static final SoundEvent BOLT_CYCLE = register("gun.bolt_cycle");
	public static final SoundEvent LEVER_CYCLE = register("gun.lever_cycle");
	public static final SoundEvent BREAK_OPEN = register("gun.break_open");
	public static final SoundEvent BREAK_CLOSE = register("gun.break_close");
	public static final SoundEvent CYLINDER_OPEN = register("gun.cylinder_open");
	public static final SoundEvent CYLINDER_CLOSE = register("gun.cylinder_close");
	public static final SoundEvent MINIGUN_SPIN = register("gun.minigun_spin");
	public static final SoundEvent DRY_FIRE = register("gun.dry_fire");
	public static final SoundEvent FIRE_MODE = register("gun.fire_mode");
	public static final SoundEvent ATTACH = register("gun.attach");
	public static final SoundEvent EXPLOSION = register("gun.explosion");
	public static final SoundEvent BOW_DRAW = register("gun.bow_draw");
	public static final SoundEvent CROSSBOW_LOAD_START = register("gun.crossbow_load_start");
	public static final SoundEvent CROSSBOW_LOAD_END = register("gun.crossbow_load_end");
	public static final SoundEvent JAM = register("gun.jam");
	public static final SoundEvent CLEAN = register("gun.clean");

	private ModSounds() {
	}

	public static SoundEvent shot(GunType type, boolean suppressed) {
		if (suppressed) {
			return type.damage() >= 8 ? SUPPRESSED_HEAVY : SUPPRESSED_LIGHT;
		}
		return SHOTS.getOrDefault(type.soundFamily(), SHOTS.get("pistol"));
	}

	private static SoundEvent register(String name) {
		ResourceLocation id = Ceniza.id(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	public static void register() {
		// Fuerza la carga de la clase.
	}
}
