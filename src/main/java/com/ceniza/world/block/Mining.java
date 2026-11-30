package com.ceniza.world.block;

import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;

/**
 * Velocidad de minado con herramienta para los bloques del entorno sin depender de las
 * etiquetas mineable/* (así no tocamos ficheros compartidos).
 */
public final class Mining {
	private Mining() {
	}

	public static float adjust(float base, Player player, TagKey<Item> tool) {
		if (tool == null) return base;
		ItemStack stack = player.getMainHandItem();
		if (stack.is(tool) && stack.getItem() instanceof TieredItem tiered) {
			return base * tiered.getTier().getSpeed();
		}
		return base;
	}
}
