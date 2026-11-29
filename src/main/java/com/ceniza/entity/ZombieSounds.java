package com.ceniza.entity;

import com.ceniza.Ceniza;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

/**
 * Sonidos propios de cada división (archivos en assets/ceniza/sounds/entity, generados con tools/sounds.py).
 * Los gruñidos de ambiente se oyen hasta a 40 bloques y el chillido hasta a 64: de noche los oyes venir.
 */
public final class ZombieSounds {
	private static final float AMBIENT_RANGE = 40.0F;

	public static final Voice WALKER = voice("walker");
	public static final Voice RUNNER = voice("runner");
	public static final Voice BRUTE = voice("brute");
	public static final Voice BLOATER = voice("bloater");
	public static final Voice CRAWLER = voice("crawler");
	public static final Voice WINGED = voice("winged");
	public static final Voice SPITTER = voice("spitter");
	public static final Voice SCREAMER = voice("screamer");
	public static final Voice STALKER = voice("stalker");

	public static final SoundEvent SPITTER_SPIT = event("entity.spitter.spit", 24.0F);
	public static final SoundEvent SCREAMER_SCREAM = event("entity.screamer.scream", 64.0F);

	private ZombieSounds() {
	}

	public record Voice(SoundEvent ambient, SoundEvent hurt, SoundEvent death) {
	}

	private static Voice voice(String name) {
		return new Voice(event("entity." + name + ".ambient", AMBIENT_RANGE),
			event("entity." + name + ".hurt", 0.0F), event("entity." + name + ".death", 0.0F));
	}

	private static SoundEvent event(String path, float range) {
		SoundEvent sound = range > 0.0F
			? SoundEvent.createFixedRangeEvent(Ceniza.id(path), range)
			: SoundEvent.createVariableRangeEvent(Ceniza.id(path));
		return Registry.register(BuiltInRegistries.SOUND_EVENT, Ceniza.id(path), sound);
	}

	/** Fuerza la carga de la clase (y el registro) desde ModEntities.register(). */
	public static void init() {
	}
}
