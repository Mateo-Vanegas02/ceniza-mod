package com.ceniza.client.gun;

import com.ceniza.gun.GunItem;
import com.ceniza.gun.GunStats;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Punteros láser de todos los jugadores con un arma que lleve uno encendido: haz tenue y punto brillante donde
 * apunta el cañón. El infrarrojo solo se ve mirando por una mira nocturna.
 */
public final class LaserRenderer {
	private static final double REACH = 96.0;

	private LaserRenderer() {
	}

	public static void register() {
		WorldRenderEvents.AFTER_TRANSLUCENT.register(LaserRenderer::render);
	}

	private static void render(WorldRenderContext ctx) {
		Minecraft mc = Minecraft.getInstance();
		ClientLevel level = mc.level;
		if (level == null || mc.player == null) {
			return;
		}
		float partial = ctx.tickCounter().getGameTimeDeltaPartialTick(true);
		Camera cam = ctx.camera();
		Vec3 camPos = cam.getPosition();
		MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
		VertexConsumer vc = null;
		PoseStack pose = new PoseStack();
		for (Player p : level.players()) {
			if (p.isSpectator() || p.distanceToSqr(camPos) > 128 * 128) continue;
			ItemStack stack = p.getMainHandItem();
			if (!(stack.getItem() instanceof GunItem)) continue;
			GunStats stats = GunStats.of(stack);
			if (!stats.laserOn) continue;
			if (stats.laser == 3 && !OpticState.nightVision()) continue;
			if (vc == null) vc = buffers.getBuffer(RenderType.lightning());
			draw(vc, pose.last().pose(), mc, level, p, stats, cam, camPos, partial);
		}
		if (vc != null) buffers.endBatch(RenderType.lightning());
	}

	private static void draw(VertexConsumer vc, Matrix4f m, Minecraft mc, ClientLevel level, Player p, GunStats stats,
			Camera cam, Vec3 camPos, float partial) {
		boolean self = p == mc.player && mc.options.getCameraType().isFirstPerson();
		Vec3 eye = p.getEyePosition(partial);
		Vec3 look = p.getViewVector(partial);
		if (self) {
			eye = camPos;
			look = new Vec3(cam.getLookVector());
		}
		Vec3 end = eye.add(look.scale(REACH));
		HitResult hit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
		Vec3 target = hit.getType() == HitResult.Type.MISS ? end : hit.getLocation();
		AABB box = p.getBoundingBox().expandTowards(look.scale(REACH)).inflate(1.0);
		EntityHitResult eh = ProjectileUtil.getEntityHitResult(p, eye, target, box,
			e -> !e.isSpectator() && e.isPickable() && e != p, eye.distanceToSqr(target));
		boolean onEntity = false;
		if (eh != null) {
			target = eh.getLocation();
			onEntity = true;
		}
		// Origen: el módulo en el lateral del guardamanos.
		Vec3 up = upOf(p, partial, self, cam);
		Vec3 right = look.cross(up).normalize();
		Vec3 origin;
		if (self) {
			float aim = GunAnimations.aimEase(partial);
			origin = eye.add(look.scale(0.55)).add(right.scale(Mth.lerp(aim, 0.2, 0.055))).add(up.scale(-Mth.lerp(aim, 0.17, 0.085)));
		} else {
			origin = eye.add(look.scale(0.75)).add(right.scale(0.3)).add(up.scale(-0.33));
		}

		float r, g, b;
		switch (stats.laser) {
			case 2 -> { r = 0.25F; g = 1.0F; b = 0.3F; }
			case 3 -> { r = 0.85F; g = 1.0F; b = 0.85F; }
			default -> { r = 1.0F; g = 0.12F; b = 0.06F; }
		}
		boolean scoped = self && GunAnimations.scoped(mc.player, partial);
		// Haz: casi invisible de día, se nota más de noche o con el infrarrojo en la nocturna.
		if (!scoped) {
			float dark = 1.0F - level.getSkyDarken(partial);
			float beam = stats.laser == 3 ? 0.35F : stats.laser == 2 ? 0.22F : 0.16F;
			beam *= Mth.lerp(dark, 1.0F, 0.6F);
			beam(vc, m, origin.subtract(camPos), target.subtract(camPos), camPos, r, g, b, beam);
		}
		// Punto donde da el láser, algo separado de la superficie hacia la cámara.
		double dist = target.distanceTo(camPos);
		Vec3 toCam = camPos.subtract(target).normalize();
		Vec3 at = target.add(toCam.scale(onEntity ? 0.08 : 0.02)).subtract(camPos);
		float size = (float) Mth.clamp(0.015 + dist * 0.0022, 0.02, 0.28);
		Vector3f left = cam.getLeftVector();
		Vector3f upv = cam.getUpVector();
		quad(vc, m, at, left, upv, size * 3.2F, r, g, b, 0.28F);
		quad(vc, m, at, left, upv, size, r, g, b, 1.0F);
		quad(vc, m, at, left, upv, size * 0.45F, 1.0F, 1.0F, 1.0F, 0.9F);
	}

	private static Vec3 upOf(Entity p, float partial, boolean self, Camera cam) {
		if (self) return new Vec3(cam.getUpVector());
		float pitch = p.getViewXRot(partial) - 90.0F;
		float yaw = p.getViewYRot(partial);
		return Vec3.directionFromRotation(pitch, yaw).normalize();
	}

	private static void beam(VertexConsumer vc, Matrix4f m, Vec3 a, Vec3 b, Vec3 camPos, float r, float g, float bl, float alpha) {
		Vec3 dir = b.subtract(a);
		if (dir.lengthSqr() < 1.0E-4) return;
		// cinta orientada a la cámara (la cámara está en el origen de estas coordenadas)
		Vec3 mid = a.add(b).scale(0.5);
		Vec3 side = dir.cross(mid).normalize();
		Vec3 sa = side.scale(0.006), sb = side.scale(0.012 + dir.length() * 0.0004);
		// por las dos caras: el tipo de render descarta las caras traseras
		Vec3[] v = {a.add(sa), a.subtract(sa), b.subtract(sb), b.add(sb)};
		float[] al = {alpha, alpha, alpha * 0.25F, alpha * 0.25F};
		for (int i = 0; i < 4; i++) vertex(vc, m, v[i], r, g, bl, al[i]);
		for (int i = 3; i >= 0; i--) vertex(vc, m, v[i], r, g, bl, al[i]);
	}

	private static void quad(VertexConsumer vc, Matrix4f m, Vec3 c, Vector3f left, Vector3f up, float s,
			float r, float g, float b, float a) {
		Vec3 l = new Vec3(left).scale(s), u = new Vec3(up).scale(s);
		Vec3[] v = {c.add(l).add(u), c.add(l).subtract(u), c.subtract(l).subtract(u), c.subtract(l).add(u)};
		for (int i = 0; i < 4; i++) vertex(vc, m, v[i], r, g, b, a);
		for (int i = 3; i >= 0; i--) vertex(vc, m, v[i], r, g, b, a);
	}

	private static void vertex(VertexConsumer vc, Matrix4f m, Vec3 p, float r, float g, float b, float a) {
		vc.addVertex(m, (float) p.x, (float) p.y, (float) p.z).setColor(r, g, b, a);
	}
}
