package com.ceniza.world;

import com.ceniza.Ceniza;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * Entorno postapocalíptico de Ceniza: bloques de ruina, Moho Ceniza y sus corazones,
 * contenedores de botín, objetos de supervivencia, rasgos del terreno, estructuras
 * (datos en data/ceniza/worldgen) y la atmósfera de ceniza del mundo.
 */
public final class ModWorld {
	private ModWorld() {
	}

	public static void register() {
		WorldBlocks.register();
		WorldItems.register();
		WorldFeatures.register();
		Atmosphere.register();
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Ceniza.id("ruins"),
			FabricItemGroup.builder().title(Component.translatable("itemGroup.ceniza.ruins"))
				.icon(() -> new ItemStack(WorldBlocks.MOLD_HEART))
				.displayItems((parameters, output) -> {
					WorldBlocks.ITEMS.values().forEach(output::accept);
					WorldItems.ITEMS.values().forEach(output::accept);
				}).build());
	}
}
