package com.ceniza.client.world;

import com.ceniza.world.WorldBlocks;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;

/** Parte de cliente del entorno: capas de render de los bloques con transparencias. */
public final class WorldClient {
	private WorldClient() {
	}

	public static void register() {
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), WorldBlocks.BARBED_WIRE, WorldBlocks.MOLD_GROWTH,
			WorldBlocks.BLOOD_STAIN, WorldBlocks.SCORCH_MARK, WorldBlocks.ASH_MOLD, WorldBlocks.RUBBLE, WorldBlocks.BOARDED_PLANKS);
	}
}
