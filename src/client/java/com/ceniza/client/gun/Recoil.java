package com.ceniza.client.gun;

import com.ceniza.gun.GunStats;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * Retroceso de cámara realista:
 * - cada disparo sube el cañón y lo desvía de lado; en ráfaga la subida crece y el lateral sigue un patrón oscilante;
 * - el golpe se aplica suave en varios fotogramas (no a saltos de tick);
 * - al dejar de disparar la mira vuelve parte del camino (recuperación), como al controlar el arma.
 */
public final class Recoil {
	private static float pendingPitch, pendingYaw, recovery;
	private static long lastNanos;
	private static int string;
	private static float phase;
	private static long lastShotMs;
	/** Balanceo del visor (en grados) que se aplica a la cámara; el HUD mueve el visor con él. */
	public static float swayX, swayY;
	private static float appliedSwayX, appliedSwayY;
	private static float swayTime;

	private Recoil() {
	}

	static void onShot(LocalPlayer player, GunStats s, int shotsInString) {
		RandomSource r = player.getRandom();
		if (shotsInString <= 1) {
			phase = r.nextFloat() * Mth.TWO_PI;
		}
		string = shotsInString;
		float scale = 1.0F;
		if (player.isUsingItem()) scale *= 0.75F;
		if (player.isCrouching()) scale *= 0.7F * s.braced;
		if (!player.onGround()) scale *= 1.3F;
		if (s.type.needsBrace() && !player.isCrouching()) scale *= 2.5F;
		float progressive = 1.0F + 0.06F * Math.min(string, 10);
		float v = s.recoilVertical * scale * progressive * (0.85F + r.nextFloat() * 0.3F);
		float pattern = 0.65F * Mth.sin(string * 0.85F + phase) + (r.nextFloat() - 0.5F);
		float h = s.recoilHorizontal * scale * pattern;
		pendingPitch += v;
		pendingYaw += h;
		recovery += v * 0.55F;
		lastShotMs = System.currentTimeMillis();
	}

	static void reset() {
		pendingPitch = pendingYaw = recovery = 0;
	}

	/** Cada fotograma: reparte el retroceso pendiente y aplica la recuperación. */
	public static void frame() {
		long now = System.nanoTime();
		float dt = lastNanos == 0 ? 0 : Math.min(0.1F, (now - lastNanos) / 1.0e9F);
		lastNanos = now;
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null || dt <= 0 || Minecraft.getInstance().isPaused()) {
			return;
		}
		float dp = 0, dy = 0;
		if (Math.abs(pendingPitch) > 0.001F || Math.abs(pendingYaw) > 0.001F) {
			float k = 1.0F - (float) Math.exp(-dt * 30.0F);
			dp = pendingPitch * k;
			dy = pendingYaw * k;
			pendingPitch -= dp;
			pendingYaw -= dy;
		}
		float back = 0;
		if (recovery > 0.001F && System.currentTimeMillis() - lastShotMs > 120) {
			back = recovery * (1.0F - (float) Math.exp(-dt * 7.0F));
			recovery -= back;
		}
		// Balanceo al mirar por un visor: menos agachado y con bípode; más si te mueves o el arma es pesada.
		float targetX = 0, targetY = 0;
		net.minecraft.world.item.ItemStack held = player.getMainHandItem();
		if (held.getItem() instanceof com.ceniza.gun.GunItem && GunAnimations.scoped(player, 1.0F)) {
			swayTime += dt;
			GunStats s = GunStats.of(held, player);
			float amp = 0.35F * (s.scopeMagnification >= 8 ? 1.0F : 0.6F);
			if (player.isCrouching()) amp *= 0.35F * s.braced;
			if (player.getDeltaMovement().horizontalDistanceSqr() > 0.001) amp *= 2.2F;
			amp *= (1.0F + s.wear) * s.aimSway;
			targetX = amp * (Mth.sin(swayTime * 1.1F) + 0.4F * Mth.sin(swayTime * 2.7F));
			targetY = amp * 0.7F * (Mth.sin(swayTime * 1.6F + 1.3F) + 0.3F * Mth.sin(swayTime * 3.1F));
		}
		float k2 = 1.0F - (float) Math.exp(-dt * 6.0F);
		swayX += (targetX - swayX) * k2;
		swayY += (targetY - swayY) * k2;
		float sdx = swayX - appliedSwayX;
		float sdy = swayY - appliedSwayY;
		appliedSwayX = swayX;
		appliedSwayY = swayY;
		dy += sdx;
		float pitchChange = -dp + back + sdy;
		if (pitchChange != 0 || dy != 0) {
			// (la recuperación y el balanceo van en la misma llamada)
			// turn() mueve también la rotación anterior: sin tirones entre ticks.
			player.turn(dy / 0.15F, pitchChange / 0.15F);
		}
	}
}
