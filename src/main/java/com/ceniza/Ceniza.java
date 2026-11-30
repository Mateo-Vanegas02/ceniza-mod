package com.ceniza;

import com.ceniza.entity.ModEntities;
import com.ceniza.gun.ModGuns;
import com.ceniza.manual.ModManual;
import com.ceniza.station.ModStations;
import com.ceniza.world.ModWorld;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Ceniza: apocalipsis zombi con armas por piezas. */
public class Ceniza implements ModInitializer {
	public static final String MOD_ID = "ceniza";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModEntities.register();
		ModGuns.register();
		ModStations.register();
		ModItems.register();
		ModManual.register();
		ModWorld.register();
		com.ceniza.skill.SkillSystem.register();
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
			handler.player.sendSystemMessage(Component.literal("Ceniza activo. El Moho Ceniza se extiende... buena suerte."))
		);
		LOGGER.info("Ceniza cargado");
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
