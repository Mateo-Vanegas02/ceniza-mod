package com.ceniza.world;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

/** Eventos del entorno (solo servidor) para que otros sistemas, como las especialidades, den experiencia. */
public final class WorldEvents {
	private WorldEvents() {
	}

	@FunctionalInterface
	public interface LootOpened {
		/** firstTime = el contenedor aún tenía su tabla de botín sin generar (nadie lo había saqueado). */
		void onLootOpened(ServerPlayer player, BlockPos pos, boolean firstTime);
	}

	@FunctionalInterface
	public interface MoldCoreDestroyed {
		void onMoldCoreDestroyed(ServerPlayer player, BlockPos pos);
	}

	public static final Event<LootOpened> LOOT_OPENED = EventFactory.createArrayBacked(LootOpened.class,
		listeners -> (player, pos, firstTime) -> {
			for (LootOpened l : listeners) l.onLootOpened(player, pos, firstTime);
		});

	public static final Event<MoldCoreDestroyed> MOLD_CORE_DESTROYED = EventFactory.createArrayBacked(MoldCoreDestroyed.class,
		listeners -> (player, pos) -> {
			for (MoldCoreDestroyed l : listeners) l.onMoldCoreDestroyed(player, pos);
		});
}
