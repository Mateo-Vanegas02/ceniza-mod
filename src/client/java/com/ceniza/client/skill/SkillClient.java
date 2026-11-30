package com.ceniza.client.skill;

import com.ceniza.skill.SkillNetworking;
import com.ceniza.skill.SkillSystem;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/** Cliente del árbol de especialidades: tecla P, paquetes y HUD. */
public final class SkillClient {
	public static KeyMapping KEY;
	private static boolean pendingProfession;

	private SkillClient() {
	}

	public static void register() {
		KEY = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.ceniza.skills", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_P, "key.categories.ceniza"));

		ClientPlayNetworking.registerGlobalReceiver(SkillNetworking.SyncPayload.TYPE, (payload, ctx) -> ctx.client().execute(() -> {
			Minecraft mc = ctx.client();
			if (mc.player != null) {
				SkillSystem.setClientView(mc.player.getUUID(), payload.decode(), payload.day(), payload.threat());
			}
		}));
		ClientPlayNetworking.registerGlobalReceiver(SkillNetworking.XpPayload.TYPE, (payload, ctx) -> ctx.client().execute(() ->
			SkillHud.popup(payload.branch(), payload.amount(), payload.levelUp())));
		ClientPlayNetworking.registerGlobalReceiver(SkillNetworking.OpenProfessionPayload.TYPE, (payload, ctx) -> ctx.client().execute(() ->
			pendingProfession = true));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> SkillSystem.setClientView(null, new com.ceniza.skill.SkillData(), 0, 0));

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			SkillHud.tick(mc);
			if (mc.player == null) return;
			// La pantalla de profesión espera a que no haya otra abierta (al entrar puede estar la de carga).
			if (pendingProfession && mc.screen == null && mc.player.tickCount > 20) {
				pendingProfession = false;
				mc.setScreen(new ProfessionScreen());
			}
			while (KEY.consumeClick()) {
				if (mc.screen == null) mc.setScreen(new SkillTreeScreen());
			}
		});
		SkillHud.register();
	}
}
