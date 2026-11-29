package com.ceniza.client.gun;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.ceniza.Ceniza;
import com.ceniza.gun.GunAttachments;
import com.ceniza.gun.GunItem;
import com.ceniza.gun.ModComponents;
import net.fabricmc.fabric.api.client.model.loading.v1.FabricBakedModelManager;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

/**
 * Modelo de un arma que dibuja sus accesorios: si hay alguno montado, pinta la base del arma, las piezas
 * que no se sustituyen (miras de hierro, bocacha, cargador, culata...) y el modelo 3D de cada accesorio
 * colocado en su punto de montaje.
 */
public final class GunBakedModel extends ForwardingBakedModel {
	private final String gun;

	public GunBakedModel(BakedModel wrapped, String gun) {
		this.wrapped = wrapped;
		this.gun = gun;
	}

	@Override
	public boolean isVanillaAdapter() {
		return false;
	}

	@Override
	public void emitItemQuads(ItemStack stack, Supplier<RandomSource> random, RenderContext ctx) {
		GunAttachments att = stack.getItem() instanceof GunItem
			? stack.getOrDefault(ModComponents.ATTACHMENTS, GunAttachments.EMPTY) : GunAttachments.EMPTY;
		if (att.isEmpty()) {
			super.emitItemQuads(stack, random, ctx);
			return;
		}
		ModelManager mm = Minecraft.getInstance().getModelManager();
		BakedModel base = ((FabricBakedModelManager) mm).getModel(GunModelPlugin.part(gun, "base"));
		if (base == null || base == mm.getMissingModel()) {
			super.emitItemQuads(stack, random, ctx);
			return;
		}
		base.emitItemQuads(stack, random, ctx);
		Map<String, String> bySlot = att.bySlot();
		List<String> groups = GunAnchors.groups().get(gun);
		for (String g : groups) {
			boolean replaced = false;
			for (String slot : bySlot.keySet()) {
				if (GunAnchors.groupOf(slot).equals(g) && GunAnchors.anchor(gun, slot) != null) replaced = true;
			}
			if (!replaced) {
				BakedModel part = ((FabricBakedModelManager) mm).getModel(GunModelPlugin.part(gun, g));
				if (part != null) part.emitItemQuads(stack, random, ctx);
			}
		}
		for (Map.Entry<String, String> e : bySlot.entrySet()) {
			float[] a = GunAnchors.anchor(gun, e.getKey());
			if (a == null) continue;
			BakedModel model = mm.getModel(ModelResourceLocation.inventory(Ceniza.id(e.getValue())));
			if (model == null || model == mm.getMissingModel()) continue;
			final float ax = a[0] / 16.0F, ay = a[1] / 16.0F;
			final float cos = Mth.cos(a[2] * Mth.DEG_TO_RAD), sin = Mth.sin(a[2] * Mth.DEG_TO_RAD);
			ctx.pushTransform(q -> {
				for (int i = 0; i < 4; i++) {
					float x = q.x(i) - 0.5F, y = q.y(i) - 0.5F;
					q.pos(i, ax + x * cos - y * sin, ay + x * sin + y * cos, q.z(i));
				}
				return true;
			});
			model.emitItemQuads(stack, random, ctx);
			ctx.popTransform();
		}
	}
}
