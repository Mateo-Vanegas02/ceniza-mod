package com.ceniza.client;

import com.ceniza.client.gun.GunClient;
import com.ceniza.client.render.ModEntityRenderers;
import net.fabricmc.api.ClientModInitializer;

public class CenizaClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ModEntityRenderers.register();
		GunClient.register();
	}
}
