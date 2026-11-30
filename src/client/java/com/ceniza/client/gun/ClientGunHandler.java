package com.ceniza.client.gun;

import com.ceniza.gun.GunItem;
import com.ceniza.gun.GunNetworking;
import com.ceniza.gun.GunStats;
import com.ceniza.gun.GunType;
import com.ceniza.gun.ModSounds;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

/** Entrada del jugador con un arma: disparo (semi, ráfaga, auto), recarga, modo de fuego, giro de la rotativa. */
public final class ClientGunHandler {
	public static final String CATEGORY = "key.categories.ceniza";
	public static KeyMapping RELOAD;
	public static KeyMapping FIRE_MODE;
	public static KeyMapping MAINTAIN;
	public static KeyMapping LASER;
	public static KeyMapping OPTIC;
	/** Tick en que empezó el mantenimiento que se está animando (-1 = ninguno). */
	static long maintainStart = -1;

	private static long ticks;
	private static long lastShotTick = -100;
	private static long semiQueued = -100;
	private static boolean triggerWasDown;
	private static int burstLeft;
	private static int shotsInString;
	static int spin;
	private static ItemStack lastStack = ItemStack.EMPTY;

	private ClientGunHandler() {
	}

	public static void register() {
		RELOAD = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.ceniza.reload", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY));
		FIRE_MODE = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.ceniza.fire_mode", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, CATEGORY));
		MAINTAIN = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.ceniza.maintain", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, CATEGORY));
		LASER = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.ceniza.laser", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, CATEGORY));
		OPTIC = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.ceniza.optic_mode", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, CATEGORY));
		ClientTickEvents.END_CLIENT_TICK.register(ClientGunHandler::tick);
	}

	public static boolean isHoldingGun(LocalPlayer player) {
		return player != null && player.getMainHandItem().getItem() instanceof GunItem;
	}

	private static void tick(Minecraft mc) {
		ticks++;
		GunHud.tick();
		LocalPlayer player = mc.player;
		GunAnimations.tick(player);
		// Fuera del renderizado: cargar o quitar el filtro de la nocturna / térmica.
		OpticState.frame(1.0F);
		if (player == null) {
			return;
		}
		ItemStack stack = player.getMainHandItem();
		if (!(stack.getItem() instanceof GunItem gun)) {
			triggerWasDown = false;
			burstLeft = 0;
			spin = 0;
			Recoil.reset();
			lastStack = ItemStack.EMPTY;
			maintainStart = -1;
			return;
		}
		if (stack.getItem() != lastStack.getItem()) {
			spin = 0;
			burstLeft = 0;
			maintainStart = -1;
		}
		lastStack = stack;
		GunType type = gun.type();
		GunStats stats = GunStats.of(stack, player);

		while (RELOAD.consumeClick()) {
			ClientPlayNetworking.send(new GunNetworking.ReloadPayload());
		}
		while (FIRE_MODE.consumeClick()) {
			ClientPlayNetworking.send(new GunNetworking.FireModePayload());
		}
		while (LASER.consumeClick()) {
			if (stats.laser > 0) {
				ClientPlayNetworking.send(new GunNetworking.LaserTogglePayload());
				player.displayClientMessage(net.minecraft.network.chat.Component.literal(stats.laserOn ? "Láser apagado" : "Láser encendido"), true);
			} else {
				player.displayClientMessage(net.minecraft.network.chat.Component.literal("Esta arma no lleva puntero (banco de armero, carril lateral)"), true);
			}
		}
		while (OPTIC.consumeClick()) {
			if (stats.optic == null) {
				player.displayClientMessage(net.minecraft.network.chat.Component.literal("Esta arma no lleva óptica"), true);
			} else if (net.minecraft.client.gui.screens.Screen.hasShiftDown()) {
				OpticState.cycleColor(player, stats.optic);
			} else {
				OpticState.cycleReticle(player, stats.optic);
			}
		}
		while (MAINTAIN.consumeClick()) {
			if (!player.getCooldowns().isOnCooldown(gun) && (GunItem.condition(stack) < 1.0F || GunItem.jammed(stack))) {
				maintainStart = ticks;
			}
			ClientPlayNetworking.send(new GunNetworking.MaintainPayload());
		}
		if (maintainStart >= 0 && ticks - maintainStart > 2 && !player.getCooldowns().isOnCooldown(gun)) {
			maintainStart = -1;
		}
		// El arco dispara al soltar el clic derecho (lo hace el servidor): el izquierdo no hace nada.
		if (type.isDrawn() && type.projectile() == GunType.Projectile.ARROW) {
			triggerWasDown = mc.options.keyAttack.isDown();
			return;
		}

		boolean down = mc.screen == null && mc.options.keyAttack.isDown() && !player.isSpectator();
		boolean pressed = down && !triggerWasDown;
		int mode = gun.fireMode(stack);

		// La rotativa tiene que girar antes de disparar.
		if (type.spinUpTicks() > 0) {
			if (down) {
				if (spin == 0) player.playSound(ModSounds.MINIGUN_SPIN, 0.8F, 1.0F);
				spin = Math.min(type.spinUpTicks(), spin + 1);
			} else {
				spin = Math.max(0, spin - 2);
			}
		}

		if (pressed) {
			semiQueued = ticks;
			if (mode == GunType.BURST && burstLeft == 0) burstLeft = 3;
		}
		boolean wantsShot = switch (mode) {
			case GunType.AUTO -> down;
			case GunType.BURST -> burstLeft > 0;
			default -> ticks - semiQueued <= 4;
		};
		boolean ready = ticks - lastShotTick >= type.cooldownTicks();
		// Con cargador no se dispara mientras recarga; la recarga cartucho a cartucho sí se corta.
		boolean reloading = player.getCooldowns().isOnCooldown(gun) && !type.reloadPerShell();
		boolean spun = type.spinUpTicks() == 0 || spin >= type.spinUpTicks();
		boolean blocked = maintainStart >= 0 || (type.isDrawn() && !GunItem.cocked(stack));
		if (pressed && type.isDrawn() && !GunItem.cocked(stack) && !player.isUsingItem()) {
			ClientPlayNetworking.send(new GunNetworking.ShootPayload(player.getXRot(), player.getYRot())); // el servidor avisa
		}
		if (wantsShot && ready && !reloading && spun && !blocked) {
			lastShotTick = ticks;
			semiQueued = -100;
			if (burstLeft > 0) burstLeft--;
			ClientPlayNetworking.send(new GunNetworking.ShootPayload(player.getXRot(), player.getYRot()));
			if (GunItem.loadedAmmo(stack) > 0 && !GunItem.jammed(stack) && GunItem.condition(stack) > 0) {
				shotsInString++;
				Recoil.onShot(player, stats, shotsInString);
				GunAnimations.onShot(type, stats);
			} else {
				burstLeft = 0;
			}
		}
		if (ticks - lastShotTick > type.cooldownTicks() + 3) {
			shotsInString = 0;
		}
		triggerWasDown = down;
	}
}
