package com.ceniza.entity;

import com.ceniza.Ceniza;
import com.ceniza.ModItems;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.List;

/** Registro de todas las divisiones de zombi, sus huevos y su aparición natural. */
public final class ModEntities {
	public static final EntityType<WalkerZombie> WALKER = register("walker",
		EntityType.Builder.of(WalkerZombie::new, MobCategory.MONSTER)
			.sized(0.66F, 2.15F).eyeHeight(1.9F).passengerAttachments(2.1F).ridingOffset(-0.7F).clientTrackingRange(8));

	public static final EntityType<RunnerZombie> RUNNER = register("runner",
		EntityType.Builder.of(RunnerZombie::new, MobCategory.MONSTER)
			.sized(0.55F, 1.9F).eyeHeight(1.6F).clientTrackingRange(10));

	public static final EntityType<BruteZombie> BRUTE = register("brute",
		EntityType.Builder.of(BruteZombie::new, MobCategory.MONSTER)
			.sized(1.3F, 2.6F).eyeHeight(2.1F).clientTrackingRange(10));

	public static final EntityType<BloaterZombie> BLOATER = register("bloater",
		EntityType.Builder.of(BloaterZombie::new, MobCategory.MONSTER)
			.sized(1.0F, 2.1F).eyeHeight(1.85F).clientTrackingRange(8));

	public static final EntityType<CrawlerZombie> CRAWLER = register("crawler",
		EntityType.Builder.of(CrawlerZombie::new, MobCategory.MONSTER)
			.sized(0.9F, 0.85F).eyeHeight(0.6F).clientTrackingRange(8));

	public static final EntityType<WingedZombie> WINGED = register("winged",
		EntityType.Builder.of(WingedZombie::new, MobCategory.MONSTER)
			.sized(0.8F, 1.8F).eyeHeight(1.55F).clientTrackingRange(10));

	public static final EntityType<SpitterZombie> SPITTER = register("spitter",
		EntityType.Builder.of(SpitterZombie::new, MobCategory.MONSTER)
			.sized(0.7F, 2.2F).eyeHeight(1.95F).clientTrackingRange(10));

	public static final EntityType<ScreamerZombie> SCREAMER = register("screamer",
		EntityType.Builder.of(ScreamerZombie::new, MobCategory.MONSTER)
			.sized(0.7F, 2.15F).eyeHeight(1.9F).clientTrackingRange(10));

	public static final EntityType<StalkerZombie> STALKER = register("stalker",
		EntityType.Builder.of(StalkerZombie::new, MobCategory.MONSTER)
			.sized(1.0F, 1.1F).eyeHeight(0.6F).clientTrackingRange(10));

	public static final EntityType<AcidSpit> ACID_SPIT = register("acid_spit",
		EntityType.Builder.<AcidSpit>of(AcidSpit::new, MobCategory.MISC)
			.sized(0.3F, 0.3F).clientTrackingRange(4).updateInterval(10));

	private static final List<Item> SPAWN_EGGS = new ArrayList<>();
	public static final Item WALKER_SPAWN_EGG = egg("walker", WALKER, 0x5C7356, 0x5A1F1F);
	public static final Item RUNNER_SPAWN_EGG = egg("runner", RUNNER, 0x6B7F4E, 0xC9B98A);
	public static final Item BRUTE_SPAWN_EGG = egg("brute", BRUTE, 0x4B5A3C, 0x7A3B2E);
	public static final Item BLOATER_SPAWN_EGG = egg("bloater", BLOATER, 0x8A9A5B, 0xD6C24A);
	public static final Item CRAWLER_SPAWN_EGG = egg("crawler", CRAWLER, 0x5E6B55, 0x6E1E1E);
	public static final Item WINGED_SPAWN_EGG = egg("winged", WINGED, 0x3E4651, 0x9B5FC0);
	public static final Item SPITTER_SPAWN_EGG = egg("spitter", SPITTER, 0x6F7A3A, 0xB5D13A);
	public static final Item SCREAMER_SPAWN_EGG = egg("screamer", SCREAMER, 0x8C8A86, 0x4A0E12);
	public static final Item STALKER_SPAWN_EGG = egg("stalker", STALKER, 0x4C3F3A, 0xC23A2A);

	private ModEntities() {
	}

	private static <T extends net.minecraft.world.entity.Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, Ceniza.id(name), builder.build(name));
	}

	private static Item egg(String name, EntityType<? extends Mob> type, int base, int spots) {
		Item item = Registry.register(BuiltInRegistries.ITEM, Ceniza.id(name + "_spawn_egg"),
			new SpawnEggItem(type, base, spots, new Item.Properties()));
		SPAWN_EGGS.add(item);
		return item;
	}

	public static void register() {
		ZombieSounds.init();
		ModEffects.init();
		FabricDefaultAttributeRegistry.register(WALKER, WalkerZombie.createAttributes());
		FabricDefaultAttributeRegistry.register(RUNNER, RunnerZombie.createAttributes());
		FabricDefaultAttributeRegistry.register(BRUTE, BruteZombie.createAttributes());
		FabricDefaultAttributeRegistry.register(BLOATER, BloaterZombie.createAttributes());
		FabricDefaultAttributeRegistry.register(CRAWLER, CrawlerZombie.createAttributes());
		FabricDefaultAttributeRegistry.register(WINGED, WingedZombie.createAttributes());
		FabricDefaultAttributeRegistry.register(SPITTER, SpitterZombie.createAttributes());
		FabricDefaultAttributeRegistry.register(SCREAMER, ScreamerZombie.createAttributes());
		FabricDefaultAttributeRegistry.register(STALKER, StalkerZombie.createAttributes());

		// Todas las divisiones aparecen solas en el Overworld, pero SOLO de noche
		// (de día no aparece ninguna y las que quedan se queman al salir el sol).
		BiomeModifications.create(Ceniza.id("replace_vanilla_zombies"))
			.add(ModificationPhase.REMOVALS, BiomeSelectors.foundInOverworld(),
				context -> context.getSpawnSettings().removeSpawnsOfEntityType(EntityType.ZOMBIE));
		nightSpawn(WALKER, 70, 2, 5);
		nightSpawn(RUNNER, 40, 2, 4);
		nightSpawn(CRAWLER, 25, 1, 3);
		nightSpawn(BLOATER, 20, 1, 2);
		nightSpawn(WINGED, 18, 1, 3);
		nightSpawn(SPITTER, 16, 1, 2);
		nightSpawn(STALKER, 14, 1, 2);
		nightSpawn(SCREAMER, 10, 1, 1);
		nightSpawn(BRUTE, 8, 1, 1);

		ItemGroupEvents.modifyEntriesEvent(ModItems.ZOMBIES_TAB).register(entries -> SPAWN_EGGS.forEach(entries::accept));
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.SPAWN_EGGS).register(entries -> SPAWN_EGGS.forEach(entries::accept));
	}

	private static <T extends Monster> void nightSpawn(EntityType<T> type, int weight, int min, int max) {
		SpawnPlacements.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
			ModEntities::canSpawnAtNight);
		BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), MobCategory.MONSTER, type, weight, min, max);
	}

	/** Aparición natural solo de noche; huevos, spawners y comandos funcionan siempre. */
	private static <T extends Monster> boolean canSpawnAtNight(EntityType<T> type, ServerLevelAccessor level, MobSpawnType reason,
			BlockPos pos, RandomSource random) {
		if ((reason == MobSpawnType.NATURAL || reason == MobSpawnType.CHUNK_GENERATION) && !level.getLevel().isNight()) {
			return false;
		}
		return Monster.checkMonsterSpawnRules(type, level, reason, pos, random);
	}

	public static List<Item> spawnEggs() {
		return SPAWN_EGGS;
	}
}
