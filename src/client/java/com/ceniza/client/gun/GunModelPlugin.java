package com.ceniza.client.gun;

import java.util.List;
import java.util.Map;

import com.ceniza.Ceniza;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;

/** Carga las piezas sueltas de cada arma y envuelve su modelo para dibujar los accesorios montados. */
public final class GunModelPlugin implements ModelLoadingPlugin {
	public static ResourceLocation part(String gun, String group) {
		return Ceniza.id("item/gun/" + gun + "__" + group);
	}

	@Override
	public void onInitializeModelLoader(Context ctx) {
		for (Map.Entry<String, List<String>> e : GunAnchors.groups().entrySet()) {
			ctx.addModels(part(e.getKey(), "base"));
			for (String g : e.getValue()) {
				ctx.addModels(part(e.getKey(), g));
			}
		}
		ctx.modifyModelAfterBake().register((model, c) -> {
			ModelResourceLocation top = c.topLevelId();
			if (model != null && top != null && top.id().getNamespace().equals(Ceniza.MOD_ID)
				&& ModelResourceLocation.INVENTORY_VARIANT.equals(top.getVariant()) && GunAnchors.has(top.id().getPath())) {
				return new GunBakedModel(model, top.id().getPath());
			}
			return model;
		});
	}
}
