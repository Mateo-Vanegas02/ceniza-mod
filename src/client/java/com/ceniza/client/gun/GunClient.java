package com.ceniza.client.gun;

import com.ceniza.client.station.StationScreen;
import com.ceniza.gun.ModGuns;
import com.ceniza.station.ModStations;
import com.ceniza.station.Station;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

/** Punto de entrada del cliente para armas y mesas. */
public final class GunClient {
	private GunClient() {
	}

	public static void register() {
		ClientGunHandler.register();
		net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin.register(new GunModelPlugin());
		net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
			com.ceniza.gun.GunNetworking.HitPayload.TYPE, (payload, context) -> GunHud.onHit(payload.kind()));
		GunHud.register();
		EntityRendererRegistry.register(ModGuns.PROJECTILE, ctx -> new ThrownItemRenderer<>(ctx, 1.25F, true));
		WorldRenderEvents.START.register(ctx -> Recoil.frame());
		LaserRenderer.register();
		for (Station s : Station.values()) {
			MenuScreens.register(ModStations.menuType(s), StationScreen::new);
		}
	}
}
