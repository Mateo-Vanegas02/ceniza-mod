package com.ceniza.gun;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

/**
 * Botín en cofres. Encontrar piezas y munición es lo fácil; las armas completas son raras.
 * Cofres "civiles" dan calibres civiles y armas improvisadas o civiles; los "militares", lo militar.
 */
public final class GunLoot {
	private static final Set<ResourceKey<LootTable>> CIVIL = Set.of(
		BuiltInLootTables.SIMPLE_DUNGEON, BuiltInLootTables.ABANDONED_MINESHAFT, BuiltInLootTables.VILLAGE_WEAPONSMITH,
		BuiltInLootTables.VILLAGE_TOOLSMITH, BuiltInLootTables.VILLAGE_ARMORER, BuiltInLootTables.SHIPWRECK_SUPPLY,
		BuiltInLootTables.DESERT_PYRAMID, BuiltInLootTables.JUNGLE_TEMPLE, BuiltInLootTables.RUINED_PORTAL,
		BuiltInLootTables.IGLOO_CHEST, BuiltInLootTables.VILLAGE_PLAINS_HOUSE, BuiltInLootTables.VILLAGE_TAIGA_HOUSE,
		BuiltInLootTables.VILLAGE_DESERT_HOUSE, BuiltInLootTables.VILLAGE_SAVANNA_HOUSE, BuiltInLootTables.VILLAGE_SNOWY_HOUSE);
	private static final Set<ResourceKey<LootTable>> MILITARY = Set.of(
		BuiltInLootTables.PILLAGER_OUTPOST, BuiltInLootTables.WOODLAND_MANSION, BuiltInLootTables.STRONGHOLD_CORRIDOR,
		BuiltInLootTables.STRONGHOLD_CROSSING, BuiltInLootTables.BASTION_OTHER, BuiltInLootTables.BASTION_TREASURE,
		BuiltInLootTables.ANCIENT_CITY, BuiltInLootTables.END_CITY_TREASURE, BuiltInLootTables.SHIPWRECK_TREASURE,
		BuiltInLootTables.BURIED_TREASURE);

	private GunLoot() {
	}

	public static void register() {
		LootTableEvents.MODIFY.register((key, builder, source, registries) -> {
			if (!source.isBuiltin()) {
				return;
			}
			boolean civil = CIVIL.contains(key);
			boolean military = MILITARY.contains(key);
			if (!civil && !military) {
				return;
			}
			Set<String> civAmmo = new LinkedHashSet<>(), milAmmo = new LinkedHashSet<>();
			for (GunType t : GunCatalog.GUNS) {
				if (t.ammoId().startsWith("minecraft:")) continue;
				String id = t.ammoId().substring("ceniza:".length());
				(t.tier().equals("mil") || t.tier().equals("esp") ? milAmmo : civAmmo).add(id);
			}
			milAmmo.removeAll(civAmmo);

			// Munición.
			LootPool.Builder ammo = LootPool.lootPool().setRolls(UniformGenerator.between(1, military ? 3 : 2));
			ammo.add(EmptyLootItem.emptyItem().setWeight(military ? 2 : 5));
			for (String id : civil ? civAmmo : milAmmo) {
				addCounted(ammo, ModGuns.AMMO.get(id), military ? 6 : 8, 3, 12);
			}
			if (military) {
				for (String id : civAmmo) addCounted(ammo, ModGuns.AMMO.get(id), 3, 4, 12);
			}
			builder.withPool(ammo);

			// Piezas.
			LootPool.Builder parts = LootPool.lootPool().setRolls(UniformGenerator.between(1, military ? 3 : 2));
			parts.add(EmptyLootItem.emptyItem().setWeight(6));
			for (String p : GunCatalog.PARTS) {
				boolean milPart = p.contains("heavy") || p.equals("fire_selector") || p.equals("polymer_stock");
				if (civil && milPart) continue;
				int max = p.equals("casing") || p.equals("primer") ? 8 : 1;
				addCounted(parts, ModGuns.PARTS.get(p), 4, 1, max);
			}
			builder.withPool(parts);

			// Accesorios.
			LootPool.Builder acc = LootPool.lootPool().setRolls(UniformGenerator.between(0, 1));
			acc.add(EmptyLootItem.emptyItem().setWeight(military ? 8 : 20));
			for (AttachmentType a : GunCatalog.ATTACHMENTS) {
				boolean rare = a.scope() || a.quiet() || a.id().equals("drum_mag");
				if (civil && rare) continue;
				acc.add(LootItem.lootTableItem(ModGuns.ATTACHMENTS.get(a.id())).setWeight(rare ? 2 : 4));
			}
			builder.withPool(acc);

			// Kits de mantenimiento.
			LootPool.Builder kits = LootPool.lootPool().setRolls(UniformGenerator.between(0, 1));
			kits.add(EmptyLootItem.emptyItem().setWeight(military ? 3 : 6));
			kits.add(LootItem.lootTableItem(ModGuns.CLEANING_KIT).setWeight(2));
			builder.withPool(kits);

			// Armas completas (raras).
			LootPool.Builder guns = LootPool.lootPool().setRolls(UniformGenerator.between(0, 1));
			guns.add(EmptyLootItem.emptyItem().setWeight(military ? 70 : 110));
			for (GunType t : GunCatalog.GUNS) {
				List<String> tiers = civil ? List.of("imp", "civ") : List.of("civ", "mil", "esp");
				if (!tiers.contains(t.tier())) continue;
				int w = switch (t.tier()) {
					case "imp" -> 6;
					case "civ" -> civil ? 4 : 2;
					case "mil" -> 3;
					default -> 1;
				};
				guns.add(LootItem.lootTableItem(ModGuns.GUNS.get(t.id())).setWeight(w));
			}
			builder.withPool(guns);
		});
	}

	private static void addCounted(LootPool.Builder pool, Item item, int weight, int min, int max) {
		if (item == null) return;
		pool.add(LootItem.lootTableItem(item).setWeight(weight)
			.apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max))));
	}
}
