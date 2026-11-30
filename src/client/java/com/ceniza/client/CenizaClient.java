package com.ceniza.client;

import com.ceniza.client.gun.GunClient;
import com.ceniza.client.manual.ManualClient;
import com.ceniza.client.render.ModEntityRenderers;
import com.ceniza.client.world.WorldClient;
import net.fabricmc.api.ClientModInitializer;

public class CenizaClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ModEntityRenderers.register();
		GunClient.register();
		ManualClient.register();
		WorldClient.register();
		com.ceniza.client.skill.SkillClient.register();
	}
}
