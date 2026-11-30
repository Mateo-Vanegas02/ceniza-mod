package com.ceniza.client.manual;

import com.ceniza.gun.GunItem;
import com.ceniza.manual.ManualItem;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

/** Tecla J y apertura del manual desde el objeto. */
public final class ManualClient {
	public static KeyMapping KEY;

	private ManualClient() {
	}

	public static void register() {
		KEY = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.ceniza.manual", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, "key.categories.ceniza"));
		ManualItem.openHook = () -> open(null);
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			while (KEY.consumeClick()) {
				if (mc.screen == null && mc.player != null) {
					open(contextKey(mc));
				}
			}
		});
	}

	/** Si llevas en la mano un arma, munición o accesorio, el manual se abre en su página. */
	private static String contextKey(Minecraft mc) {
		ItemStack held = mc.player.getMainHandItem();
		if (held.isEmpty()) return null;
		String id = BuiltInRegistries.ITEM.getKey(held.getItem()).toString();
		return id.startsWith("ceniza:") || held.getItem() instanceof GunItem ? id : null;
	}

	public static void open(String key) {
		Minecraft mc = Minecraft.getInstance();
		mc.setScreen(new ManualScreen(key));
	}
}
