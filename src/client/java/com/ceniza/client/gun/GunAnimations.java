package com.ceniza.client.gun;

import com.ceniza.gun.GunItem;
import com.ceniza.gun.GunStats;
import com.ceniza.gun.GunType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * Animaciones del arma en primera persona: retroceso, acción (bombeo, palanca, cerrojo), apuntar,
 * giro de la rotativa y recarga según el tipo. Se aplican antes de que Minecraft coloque el objeto en la mano.
 */
public final class GunAnimations {
	private static float recoil, prevRecoil;
	private static float aim, prevAim;
	private static int actionTicks = -1;
	private static GunType.Action action = GunType.Action.SEMI;
	private static float recoilStrength = 1.0F;
	private static float spinAngle, prevSpinAngle;

	private GunAnimations() {
	}

	static void onShot(GunType type, GunStats stats) {
		recoil = 1.0F;
		prevRecoil = 1.0F;
		recoilStrength = Mth.clamp(stats.recoilVertical / 2.4F, 0.35F, 2.2F);
		if (type.action() == GunType.Action.PUMP || type.action() == GunType.Action.LEVER || type.action() == GunType.Action.BOLT) {
			actionTicks = 0;
			action = type.action();
		}
	}

	static void tick(LocalPlayer player) {
		prevRecoil = recoil;
		recoil = Math.max(0.0F, recoil - 0.3F);
		prevAim = aim;
		boolean aiming = false;
		float speed = 0.25F;
		if (player != null && player.isUsingItem() && player.getUseItem().getItem() instanceof GunItem
			&& !GunItem.cranking(player, player.getUseItem()) && ClientGunHandler.maintainStart < 0) {
			aiming = true;
			speed *= GunStats.of(player.getUseItem()).aimSpeed;
		}
		aim = Mth.clamp(aim + (aiming ? speed : -0.25F), 0.0F, 1.0F);
		if (actionTicks >= 0) {
			actionTicks++;
			if (actionTicks > 18) actionTicks = -1;
		}
		prevSpinAngle = spinAngle;
		spinAngle += ClientGunHandler.spin * 6.0F;
	}

	/** Progreso de apuntar suavizado (0 = cadera, 1 = apuntando). */
	public static float aimEase(float partial) {
		float a = Mth.lerp(partial, prevAim, aim);
		return a * a * (3 - 2 * a);
	}

	/** Con mira telescópica y apuntando del todo se ve el visor, no el arma. */
	public static boolean scoped(LocalPlayer player, float partial) {
		if (player == null || !(player.getMainHandItem().getItem() instanceof GunItem)) return false;
		return aimEase(partial) > 0.85F && GunStats.of(player.getMainHandItem()).scope;
	}

	public static void apply(PoseStack pose, LocalPlayer player, ItemStack stack, float partial) {
		GunItem gun = (GunItem) stack.getItem();
		GunType type = gun.type();
		float r = Mth.lerp(partial, prevRecoil, recoil);
		float ease = aimEase(partial);

		// Apuntar: el arma se centra y sube hacia los ojos.
		pose.translate(-0.56F * ease, 0.13F * ease, 0.08F * ease);

		// Retroceso: el arma golpea hacia atrás y sube el cañón; apuntando se nota menos.
		float kick = r * r * recoilStrength * (1.0F - 0.45F * ease);
		pose.translate(0.0F, 0.02F * kick, 0.12F * kick);
		pose.mulPose(Axis.XP.rotationDegrees(6.0F * kick));
		pose.mulPose(Axis.ZP.rotationDegrees(1.5F * kick * Mth.sin(prevSpinAngle + r * 7.0F)));

		// Vibración de la rotativa girando.
		if (ClientGunHandler.spin > 0) {
			float s = ClientGunHandler.spin / (float) Math.max(1, type.spinUpTicks());
			float t = Mth.lerp(partial, prevSpinAngle, spinAngle);
			pose.translate(0.004F * s * Mth.sin(t * 0.9F), 0.004F * s * Mth.cos(t * 1.3F), 0.0F);
		}

		// Acción manual después del disparo.
		if (actionTicks >= 6 && actionTicks <= 18) {
			float t = Mth.clamp((actionTicks - 6 + partial) / 12.0F, 0.0F, 1.0F);
			float p = Mth.sin(t * Mth.PI);
			switch (action) {
				case PUMP -> {
					pose.translate(0.0F, -0.03F * p, 0.07F * p);
					pose.mulPose(Axis.ZP.rotationDegrees(-8.0F * p));
				}
				case LEVER -> {
					// Palanca: el arma bascula hacia abajo y vuelve.
					pose.translate(0.0F, -0.02F * p, 0.02F * p);
					pose.mulPose(Axis.XP.rotationDegrees(-14.0F * p));
				}
				case BOLT -> {
					// Cerrojo: gira hacia dentro, tirón atrás.
					pose.translate(-0.04F * p, -0.04F * p, 0.05F * p);
					pose.mulPose(Axis.ZP.rotationDegrees(18.0F * p));
				}
				default -> {
				}
			}
		}

		// Arco: el arma se acerca mientras tensas y tiembla un poco a tope.
		if (type.isDrawn()) {
			float drawn = Math.min(1.0F, (GunItem.drawTime(player, stack) + partial) / type.drawTicks());
			if (type.projectile() == GunType.Projectile.ARROW && GunItem.drawTime(player, stack) > 0) {
				float shake = drawn >= 1.0F ? 0.003F * Mth.sin((player.tickCount + partial) * 2.3F) : 0.0F;
				pose.translate(shake, 0.02F * drawn + shake, 0.10F * drawn);
			} else if (GunItem.cranking(player, stack)) {
				// Ballesta: se baja e inclina mientras giras la manivela.
				float crank = Mth.sin((player.tickCount + partial) * 0.9F);
				pose.translate(0.0F, -0.16F * Math.min(1.0F, drawn * 3.0F), 0.04F);
				pose.mulPose(Axis.XP.rotationDegrees(-25.0F * Math.min(1.0F, drawn * 3.0F) + 2.0F * crank));
			}
		}

		// Mantenimiento: el arma se gira de lado, se baja y se "trabaja" con pequeños golpes.
		float cd = player.getCooldowns().getCooldownPercent(gun, partial);
		if (ClientGunHandler.maintainStart >= 0 && cd > 0.0F) {
			float t = 1.0F - cd;
			float in = Mth.clamp(t * 6.0F, 0.0F, 1.0F) * Mth.clamp((1.0F - t) * 6.0F, 0.0F, 1.0F);
			float tap = Mth.abs(Mth.sin(t * Mth.PI * 9.0F)) * in;
			pose.translate(-0.22F * in, -0.12F * in - 0.01F * tap, -0.05F * in);
			pose.mulPose(Axis.YP.rotationDegrees(55.0F * in));
			pose.mulPose(Axis.ZP.rotationDegrees(25.0F * in + 3.0F * tap));
			return;
		}

		// Recarga según el tipo.
		if (cd > 0.0F) {
			float progress = 1.0F - cd;
			float dip = Mth.sin(Mth.clamp(progress * 1.15F, 0.0F, 1.0F) * Mth.PI);
			switch (type.reloadKind()) {
				case SHELL -> {
					float push = Mth.abs(Mth.sin(progress * Mth.PI * Math.max(1, type.magazine())));
					pose.translate(0.0F, -0.12F * dip, 0.02F * push * dip);
					pose.mulPose(Axis.ZP.rotationDegrees(-28.0F * dip));
				}
				case BREAK, SINGLE -> {
					// Se abre (cañón abajo), entra el cartucho, se cierra de golpe.
					pose.translate(0.0F, -0.15F * dip, 0.0F);
					pose.mulPose(Axis.XP.rotationDegrees(-30.0F * dip));
				}
				case REVOLVER -> {
					pose.translate(-0.06F * dip, -0.12F * dip, 0.0F);
					pose.mulPose(Axis.ZP.rotationDegrees(40.0F * dip));
				}
				default -> {
					pose.translate(0.0F, -0.28F * dip, 0.05F * dip);
					pose.mulPose(Axis.XP.rotationDegrees(-22.0F * dip));
					pose.mulPose(Axis.ZP.rotationDegrees(-35.0F * dip));
					if (progress > 0.75F) {
						float slap = Mth.sin((progress - 0.75F) / 0.25F * Mth.PI);
						pose.translate(0.0F, 0.03F * slap, 0.0F);
					}
				}
			}
		}
	}
}
