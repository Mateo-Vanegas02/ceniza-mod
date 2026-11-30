package com.ceniza.world;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

import com.ceniza.Ceniza;
import com.ceniza.entity.ModEffects;
import com.ceniza.world.item.LoreItem;
import com.ceniza.world.item.MedicalItem;
import com.ceniza.world.item.SurvivorNoteItem;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.UseAnim;

/** Objetos de botín y supervivencia del mundo en ruinas. */
public final class WorldItems {
	public static final Map<String, Item> ITEMS = new LinkedHashMap<>();
	public static Item SCRAP_METAL, ELECTRONICS, DUCT_TAPE, CLOTH_RAG, BATTERY, DOG_TAGS, MOLD_SPORES, MOLD_CORE;
	public static Item BANDAGE, PAINKILLERS, ANTIBIOTICS, CANNED_FOOD, MILITARY_RATION, SURVIVOR_NOTE;

	private WorldItems() {
	}

	public static void register() {
		SCRAP_METAL = item("scrap_metal", LoreItem::new, new Item.Properties());
		ELECTRONICS = item("electronics", LoreItem::new, new Item.Properties());
		DUCT_TAPE = item("duct_tape", LoreItem::new, new Item.Properties().stacksTo(16));
		CLOTH_RAG = item("cloth_rag", LoreItem::new, new Item.Properties());
		BATTERY = item("battery", LoreItem::new, new Item.Properties().stacksTo(16));
		DOG_TAGS = item("dog_tags", LoreItem::new, new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON));
		MOLD_SPORES = item("mold_spores", LoreItem::new, new Item.Properties());
		MOLD_CORE = item("mold_core", LoreItem::new, new Item.Properties().stacksTo(16).rarity(Rarity.RARE));

		BANDAGE = item("bandage", props -> new MedicalItem(props, 40, UseAnim.BOW, SoundEvents.WOOL_PLACE, e -> {
			e.removeEffect(ModEffects.BLEEDING);
			e.heal(3.0F);
		}), new Item.Properties().stacksTo(16));
		PAINKILLERS = item("painkillers", props -> new MedicalItem(props, 24, UseAnim.EAT, SoundEvents.GENERIC_EAT, e -> {
			e.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0));
			e.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
			e.removeEffect(MobEffects.WEAKNESS);
		}), new Item.Properties().stacksTo(16));
		ANTIBIOTICS = item("antibiotics", props -> new MedicalItem(props, 32, UseAnim.EAT, SoundEvents.GENERIC_EAT, e -> {
			e.removeEffect(MobEffects.POISON);
			e.removeEffect(MobEffects.HUNGER);
			e.removeEffect(MobEffects.CONFUSION);
			e.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 600, 0));
		}), new Item.Properties().stacksTo(8).rarity(Rarity.UNCOMMON));

		CANNED_FOOD = item("canned_food", LoreItem::new, new Item.Properties()
			.food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.7F).build()));
		MILITARY_RATION = item("military_ration", LoreItem::new, new Item.Properties().stacksTo(16)
			.food(new FoodProperties.Builder().nutrition(10).saturationModifier(0.9F)
				.effect(new MobEffectInstance(MobEffects.ABSORPTION, 400, 0), 1.0F).build()));
		SURVIVOR_NOTE = item("survivor_note", SurvivorNoteItem::new, new Item.Properties().stacksTo(1));
	}

	private static Item item(String id, Function<Item.Properties, Item> factory, Item.Properties props) {
		Item item = Registry.register(BuiltInRegistries.ITEM, Ceniza.id(id), factory.apply(props));
		ITEMS.put(id, item);
		return item;
	}
}
