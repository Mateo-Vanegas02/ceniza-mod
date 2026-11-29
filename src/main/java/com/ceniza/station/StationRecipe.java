package com.ceniza.station;

import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Receta sin forma con cantidades: "pon estos ingredientes en los huecos". */
public record StationRecipe(Station station, String resultId, int count, List<Ingredient> ingredients) {
	public record Ingredient(String itemId, int count) {
		public Item item() {
			return BuiltInRegistries.ITEM.get(ResourceLocation.parse(itemId));
		}
	}

	public ItemStack result() {
		Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(resultId));
		return new ItemStack(item, count);
	}
}
