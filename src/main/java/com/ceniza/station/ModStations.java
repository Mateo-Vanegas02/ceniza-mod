package com.ceniza.station;

import java.util.EnumMap;
import java.util.Map;

import com.ceniza.Ceniza;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class ModStations {
	private static final Map<Station, Block> BLOCKS = new EnumMap<>(Station.class);
	private static final Map<Station, Item> ITEMS = new EnumMap<>(Station.class);
	private static final Map<Station, MenuType<StationMenu>> MENUS = new EnumMap<>(Station.class);

	private ModStations() {
	}

	public static void register() {
		for (Station s : Station.values()) {
			BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
				.mapColor(s == Station.GUNSMITH_BENCH ? MapColor.WOOD : MapColor.METAL)
				.strength(3.5F, 6.0F)
				.sound(s == Station.GUNSMITH_BENCH ? SoundType.WOOD : SoundType.METAL)
				.noOcclusion();
			Block block = Registry.register(BuiltInRegistries.BLOCK, Ceniza.id(s.id), new StationBlock(s, props));
			BLOCKS.put(s, block);
			ITEMS.put(s, Registry.register(BuiltInRegistries.ITEM, Ceniza.id(s.id), new BlockItem(block, new Item.Properties())));
			MENUS.put(s, Registry.register(BuiltInRegistries.MENU, Ceniza.id(s.id),
				new MenuType<>((id, inv) -> new StationMenu(s, id, inv), FeatureFlags.VANILLA_SET)));
		}
	}

	public static Block block(Station s) {
		return BLOCKS.get(s);
	}

	public static Item item(Station s) {
		return ITEMS.get(s);
	}

	public static MenuType<StationMenu> menuType(Station s) {
		return MENUS.get(s);
	}
}
