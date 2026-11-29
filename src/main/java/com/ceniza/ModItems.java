package com.ceniza;

import com.ceniza.gun.GunItem;
import com.ceniza.gun.ModGuns;
import com.ceniza.station.ModStations;
import com.ceniza.station.Station;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Pestañas del inventario creativo. Los zombis añaden sus huevos a ZOMBIES_TAB desde su propio registro. */
public final class ModItems {
	public static final ResourceKey<CreativeModeTab> WEAPONS_TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB, Ceniza.id("weapons"));
	public static final ResourceKey<CreativeModeTab> ZOMBIES_TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB, Ceniza.id("zombies"));

	private ModItems() {
	}

	public static void register() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, WEAPONS_TAB,
			FabricItemGroup.builder().title(Component.translatable("itemGroup.ceniza.weapons"))
				.icon(() -> new ItemStack(ModGuns.GUNS.get("assault_rifle")))
				.displayItems((parameters, output) -> {
					for (GunItem gun : ModGuns.GUNS.values()) {
						output.accept(gun.loadedStack());
					}
				}).build());
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Ceniza.id("workshop"),
			FabricItemGroup.builder().title(Component.translatable("itemGroup.ceniza.workshop"))
				.icon(() -> new ItemStack(ModStations.item(Station.GUNSMITH_BENCH)))
				.displayItems((parameters, output) -> {
					for (Station s : Station.values()) output.accept(ModStations.item(s));
					ModGuns.AMMO.values().forEach(output::accept);
					ModGuns.ATTACHMENTS.values().forEach(output::accept);
					ModGuns.PARTS.values().forEach(output::accept);
				}).build());
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ZOMBIES_TAB,
			FabricItemGroup.builder().title(Component.translatable("itemGroup.ceniza.zombies"))
				.icon(() -> new ItemStack(net.minecraft.world.item.Items.ZOMBIE_HEAD))
				.displayItems((parameters, output) -> {
				}).build());

		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(entries -> {
			for (GunItem gun : ModGuns.GUNS.values()) entries.accept(gun.loadedStack());
			for (Item a : ModGuns.AMMO.values()) entries.accept(a);
		});
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(entries -> {
			for (Station s : Station.values()) entries.accept(ModStations.item(s));
		});
	}
}
