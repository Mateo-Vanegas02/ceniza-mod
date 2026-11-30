package com.ceniza.world;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

import com.ceniza.Ceniza;
import com.ceniza.world.block.AshLayerBlock;
import com.ceniza.world.block.AshMoldBlock;
import com.ceniza.world.block.BarbedWireBlock;
import com.ceniza.world.block.DecalBlock;
import com.ceniza.world.block.LootContainerBlock;
import com.ceniza.world.block.LootContainerBlockEntity;
import com.ceniza.world.block.MoldGrowthBlock;
import com.ceniza.world.block.MoldHeartBlock;
import com.ceniza.world.block.MoldHeartBlockEntity;
import com.ceniza.world.block.PanelBlock;
import com.ceniza.world.block.RubbleBlock;
import com.ceniza.world.block.RuinBlock;
import com.ceniza.world.block.ToxicBarrelBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ColorRGBA;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ColoredFallingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class WorldBlocks {
	public static final Map<String, Block> BLOCKS = new LinkedHashMap<>();
	public static final Map<String, Item> ITEMS = new LinkedHashMap<>();
	public static final Map<LootContainerBlock.Kind, Block> CONTAINERS = new EnumMap<>(LootContainerBlock.Kind.class);

	public static Block ASH_LAYER, ASH_BLOCK, ASH_MOLD, MOLD_GROWTH, MOLD_HEART;
	public static Block RUBBLE, ASPHALT, CRACKED_ASPHALT, CRACKED_CONCRETE, RUSTED_METAL, RUSTED_SHEET_METAL;
	public static Block BARBED_WIRE, SANDBAGS, BOARDED_PLANKS, TOXIC_BARREL, BLOOD_STAIN, SCORCH_MARK;

	public static BlockEntityType<LootContainerBlockEntity> LOOT_CONTAINER_BE;
	public static BlockEntityType<MoldHeartBlockEntity> MOLD_HEART_BE;

	private WorldBlocks() {
	}

	private static BlockBehaviour.Properties p() {
		return BlockBehaviour.Properties.of();
	}

	public static void register() {
		ASH_LAYER = block("ash_layer", AshLayerBlock::new, p().mapColor(MapColor.COLOR_GRAY).replaceable().forceSolidOff()
			.strength(0.1F).sound(SoundType.SAND).isViewBlocking((s, l, pos) -> s.getValue(AshLayerBlock.LAYERS) >= 8)
			.pushReaction(PushReaction.DESTROY));
		ASH_BLOCK = block("ash_block", props -> new ColoredFallingBlock(new ColorRGBA(0xFF6B6764), props),
			p().mapColor(MapColor.COLOR_GRAY).strength(0.5F).sound(SoundType.SAND).instrument(NoteBlockInstrument.SNARE));
		ASH_MOLD = block("ash_mold", AshMoldBlock::new, p().mapColor(MapColor.TERRACOTTA_GRAY).randomTicks().strength(0.6F)
			.sound(SoundType.NYLIUM));
		MOLD_GROWTH = block("mold_growth", MoldGrowthBlock::new, p().mapColor(MapColor.TERRACOTTA_ORANGE).noCollission().instabreak()
			.sound(SoundType.FUNGUS).lightLevel(s -> 5).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY));
		MOLD_HEART = block("mold_heart", MoldHeartBlock::new, p().mapColor(MapColor.TERRACOTTA_RED).strength(4.0F, 6.0F)
			.sound(SoundType.WART_BLOCK).lightLevel(s -> 8).noOcclusion(), new Item.Properties().rarity(Rarity.UNCOMMON));

		RUBBLE = block("rubble", RubbleBlock::new, p().mapColor(MapColor.STONE).strength(0.8F).sound(SoundType.GRAVEL).noOcclusion());
		ASPHALT = block("asphalt", props -> new RuinBlock(ItemTags.PICKAXES, props), p().mapColor(MapColor.COLOR_BLACK).strength(1.8F, 6.0F)
			.sound(SoundType.STONE).instrument(NoteBlockInstrument.BASEDRUM));
		CRACKED_ASPHALT = block("cracked_asphalt", props -> new RuinBlock(ItemTags.PICKAXES, props), p().mapColor(MapColor.COLOR_BLACK)
			.strength(1.5F, 6.0F).sound(SoundType.STONE).instrument(NoteBlockInstrument.BASEDRUM));
		CRACKED_CONCRETE = block("cracked_concrete", props -> new RuinBlock(ItemTags.PICKAXES, props), p().mapColor(MapColor.COLOR_LIGHT_GRAY)
			.strength(1.6F, 6.0F).sound(SoundType.STONE).instrument(NoteBlockInstrument.BASEDRUM));
		RUSTED_METAL = block("rusted_metal", props -> new RuinBlock(ItemTags.PICKAXES, props), p().mapColor(MapColor.TERRACOTTA_ORANGE)
			.strength(3.0F, 6.0F).sound(SoundType.METAL));
		RUSTED_SHEET_METAL = block("rusted_sheet_metal", props -> new RuinBlock(ItemTags.PICKAXES, props), p().mapColor(MapColor.TERRACOTTA_ORANGE)
			.strength(2.0F, 4.0F).sound(SoundType.METAL));

		BARBED_WIRE = block("barbed_wire", BarbedWireBlock::new, p().mapColor(MapColor.METAL).noCollission().strength(1.0F)
			.sound(SoundType.CHAIN).noOcclusion().pushReaction(PushReaction.DESTROY));
		SANDBAGS = block("sandbags", props -> new RuinBlock(ItemTags.SHOVELS, props), p().mapColor(MapColor.SAND).strength(1.2F, 18.0F)
			.sound(SoundType.WOOL));
		BOARDED_PLANKS = block("boarded_planks", PanelBlock::new, p().mapColor(MapColor.WOOD).strength(2.0F, 3.0F).sound(SoundType.WOOD)
			.noOcclusion().ignitedByLava());
		TOXIC_BARREL = block("toxic_barrel", ToxicBarrelBlock::new, p().mapColor(MapColor.COLOR_YELLOW).strength(1.5F, 3.0F)
			.sound(SoundType.METAL).noOcclusion().lightLevel(s -> 3));
		BLOOD_STAIN = block("blood_stain", DecalBlock::new, p().mapColor(MapColor.COLOR_RED).noCollission().instabreak().replaceable()
			.sound(SoundType.SLIME_BLOCK).noOcclusion().pushReaction(PushReaction.DESTROY));
		SCORCH_MARK = block("scorch_mark", DecalBlock::new, p().mapColor(MapColor.COLOR_BLACK).noCollission().instabreak().replaceable()
			.sound(SoundType.SAND).noOcclusion().pushReaction(PushReaction.DESTROY));

		for (LootContainerBlock.Kind kind : LootContainerBlock.Kind.values()) {
			SoundType sound = switch (kind) {
				case SUPPLY_CRATE -> SoundType.WOOD;
				case SURVIVOR_REMAINS -> SoundType.BONE_BLOCK;
				default -> SoundType.METAL;
			};
			float hardness = kind == LootContainerBlock.Kind.SURVIVOR_REMAINS ? 0.8F : 2.5F;
			CONTAINERS.put(kind, block(kind.id, props -> new LootContainerBlock(kind, props),
				p().mapColor(kind == LootContainerBlock.Kind.SUPPLY_CRATE ? MapColor.COLOR_GREEN : MapColor.METAL)
					.strength(hardness, 4.0F).sound(sound).noOcclusion()));
		}

		LOOT_CONTAINER_BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Ceniza.id("loot_container"),
			BlockEntityType.Builder.of(LootContainerBlockEntity::new, CONTAINERS.values().toArray(Block[]::new)).build(null));
		MOLD_HEART_BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Ceniza.id("mold_heart"),
			BlockEntityType.Builder.of(MoldHeartBlockEntity::new, MOLD_HEART).build(null));
	}

	private static Block block(String id, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		return block(id, factory, props, new Item.Properties());
	}

	private static Block block(String id, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props, Item.Properties itemProps) {
		Block block = Registry.register(BuiltInRegistries.BLOCK, Ceniza.id(id), factory.apply(props));
		BLOCKS.put(id, block);
		ITEMS.put(id, Registry.register(BuiltInRegistries.ITEM, Ceniza.id(id), new BlockItem(block, itemProps)));
		return block;
	}
}
