package com.ceniza.gun;

import com.ceniza.station.Station;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

/** Eventos de las armas y las mesas para otros sistemas (experiencia, logros...). Solo en el servidor. */
public final class GunEvents {
	private GunEvents() {
	}

	/** Un disparo (bala o proyectil del arma) ha dañado a una entidad. */
	public static final Event<Hit> HIT = EventFactory.createArrayBacked(Hit.class, listeners -> (player, gun, target, distance, headshot, damage, killed) -> {
		for (Hit l : listeners) l.onHit(player, gun, target, distance, headshot, damage, killed);
	});

	/** El jugador ha cogido el resultado de una receta de estación (no cuenta montar/desmontar accesorios). */
	public static final Event<Craft> CRAFT = EventFactory.createArrayBacked(Craft.class, listeners -> (player, station, result) -> {
		for (Craft l : listeners) l.onCraft(player, station, result);
	});

	@FunctionalInterface
	public interface Hit {
		/**
		 * @param gun tipo de arma usada
		 * @param distance distancia recorrida por la bala en bloques
		 * @param headshot impacto en la cabeza
		 * @param damage daño aplicado
		 * @param killed el objetivo ha muerto con este impacto
		 */
		void onHit(ServerPlayer player, GunType gun, Entity target, double distance, boolean headshot, float damage, boolean killed);
	}

	@FunctionalInterface
	public interface Craft {
		void onCraft(ServerPlayer player, Station station, ItemStack result);
	}
}
