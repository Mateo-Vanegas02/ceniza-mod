package com.ceniza.manual;

import com.ceniza.Ceniza;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

/**
 * El manual de campo del mod. Todo su contenido se genera en el cliente a partir del código
 * (GunCatalog, StationRecipes, registros de zombis) y de los textos de assets/ceniza/manual/manual.json.
 */
public final class ModManual {
	public static final String GIVEN_TAG = "ceniza_manual_given";
	public static Item FIELD_MANUAL;

	private ModManual() {
	}

	public static void register() {
		FIELD_MANUAL = Registry.register(BuiltInRegistries.ITEM, Ceniza.id("field_manual"),
			new ManualItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

		ItemGroupEvents.modifyEntriesEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB, Ceniza.id("workshop")))
			.register(entries -> entries.accept(FIELD_MANUAL));
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
			.register(entries -> entries.accept(FIELD_MANUAL));

		// La primera vez que alguien entra al mundo recibe el manual.
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			var player = handler.player;
			if (!player.getTags().contains(GIVEN_TAG)) {
				player.addTag(GIVEN_TAG);
				if (!player.getInventory().add(new ItemStack(FIELD_MANUAL))) {
					player.drop(new ItemStack(FIELD_MANUAL), false);
				}
			}
		});
	}
}
