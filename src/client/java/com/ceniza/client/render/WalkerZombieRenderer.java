package com.ceniza.client.render;

import com.ceniza.entity.WalkerZombie;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/** Errante: usa el modelo propio encorvado (ya no el del zombi vanilla). */
public class WalkerZombieRenderer extends DivisionZombieRenderer<WalkerZombie> {
	public WalkerZombieRenderer(EntityRendererProvider.Context context) {
		super(context, ModEntityRenderers.WALKER, "walker", 1.0F);
	}
}
