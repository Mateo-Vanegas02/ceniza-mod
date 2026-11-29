package com.ceniza.gun;

import java.util.LinkedHashMap;
import java.util.Map;

import com.ceniza.Ceniza;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/** Registra armas, munición, piezas, accesorios y el proyectil a partir de {@link GunCatalog}. */
public final class ModGuns {
	public static final Map<String, GunItem> GUNS = new LinkedHashMap<>();
	public static final Map<String, Item> AMMO = new LinkedHashMap<>();
	public static final Map<String, Item> PARTS = new LinkedHashMap<>();
	public static final Map<String, AttachmentItem> ATTACHMENTS = new LinkedHashMap<>();
	/** Kit de mantenimiento: 6 usos. V con el arma en la mano, o en el banco de armero junto al arma. */
	public static Item CLEANING_KIT;

	public static final EntityType<GunProjectile> PROJECTILE = Registry.register(BuiltInRegistries.ENTITY_TYPE, Ceniza.id("gun_projectile"),
		EntityType.Builder.<GunProjectile>of(GunProjectile::new, MobCategory.MISC)
			.sized(0.25F, 0.25F).clientTrackingRange(8).updateInterval(2).build("gun_projectile"));

	private ModGuns() {
	}

	private static <T extends Item> T register(String name, T item) {
		return Registry.register(BuiltInRegistries.ITEM, Ceniza.id(name), item);
	}

	public static void register() {
		ModSounds.register();
		ModComponents.register();

		for (GunCatalog.AmmoDef a : GunCatalog.AMMO) {
			AMMO.put(a.id(), register(a.id(), new AmmoItem(new Item.Properties().stacksTo(a.stack()), a.caliber(), a.damage(), a.pellets())));
		}
		for (String p : GunCatalog.PARTS) {
			PARTS.put(p, register(p, new Item(new Item.Properties())));
		}
		for (AttachmentType t : GunCatalog.ATTACHMENTS) {
			ATTACHMENTS.put(t.id(), register(t.id(), new AttachmentItem(t, new Item.Properties().stacksTo(16))));
		}
		CLEANING_KIT = register("cleaning_kit", new Item(new Item.Properties().durability(6)));
		for (GunType t : GunCatalog.GUNS) {
			Item.Properties props = new Item.Properties();
			if (t.heavy()) {
				double slow = t.needsBrace() || t.spinUpTicks() > 0 ? -0.3 : -0.15;
				props.attributes(ItemAttributeModifiers.builder()
					.add(Attributes.MOVEMENT_SPEED, new AttributeModifier(Ceniza.id("heavy_gun"), slow, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.MAINHAND)
					.build());
			}
			props.rarity(switch (t.tier()) {
				case "mil" -> Rarity.UNCOMMON;
				case "esp" -> Rarity.RARE;
				default -> Rarity.COMMON;
			});
			GUNS.put(t.id(), register(t.id(), new GunItem(t, props)));
		}

		// El kit va en la pestaña del taller y en herramientas.
		net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents.modifyEntriesEvent(net.minecraft.resources.ResourceKey.create(
			net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB, Ceniza.id("workshop"))).register(e -> e.accept(CLEANING_KIT));
		net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents.modifyEntriesEvent(net.minecraft.world.item.CreativeModeTabs.TOOLS_AND_UTILITIES)
			.register(e -> e.accept(CLEANING_KIT));

		GunNetworking.registerCommon();
		GunLogic.register();
		GunLoot.register();
	}
}
