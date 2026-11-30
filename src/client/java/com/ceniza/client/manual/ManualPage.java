package com.ceniza.client.manual;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Datos del manual: categorías, entradas y los bloques que forman cada página. */
public final class ManualPage {
	private ManualPage() {
	}

	/** Un bloque de contenido dentro de una página. */
	public sealed interface Block permits Heading, Text, Stat, Items, Recipe, Spacer {
	}

	/** Subtítulo de sección. */
	public record Heading(String text) implements Block {
	}

	/** Párrafo; bullet = con viñeta. Admite códigos de color §. */
	public record Text(String text, boolean bullet) implements Block {
	}

	/** Fila de estadística con barra opcional (frac < 0 = sin barra). */
	public record Stat(String label, String value, float frac) implements Block {
	}

	/** Fila de objetos (iconos con cantidad); se puede hacer clic para saltar a su entrada. */
	public record Items(List<ItemStack> stacks) implements Block {
	}

	/** Receta: ingredientes → resultado, con dónde se hace. */
	public record Recipe(String where, List<ItemStack> ingredients, ItemStack result) implements Block {
	}

	public record Spacer(int height) implements Block {
	}

	/** Una página del manual. key = id del objeto ("ceniza:assault_rifle"), "entity:ceniza:walker" o "guide:id". */
	public static final class Entry {
		public final String key;
		public final String title;
		public final String subtitle;
		public final ItemStack icon;
		/** Subgrupo dentro de la lista de la categoría ("Pistolas", "Mutaciones"...). */
		public final String group;
		public final List<Block> blocks = new ArrayList<>();
		public Category category;

		public Entry(String key, String title, String subtitle, ItemStack icon, String group) {
			this.key = key;
			this.title = title;
			this.subtitle = subtitle;
			this.icon = icon;
			this.group = group;
		}

		public Entry heading(String text) {
			blocks.add(new Heading(text));
			return this;
		}

		public Entry text(String text) {
			blocks.add(new Text(text, false));
			return this;
		}

		public Entry bullet(String text) {
			blocks.add(new Text(text, true));
			return this;
		}

		public Entry stat(String label, String value, float frac) {
			blocks.add(new Stat(label, value, frac));
			return this;
		}

		public Entry items(List<ItemStack> stacks) {
			if (!stacks.isEmpty()) blocks.add(new Items(stacks));
			return this;
		}

		public Entry space() {
			blocks.add(new Spacer(4));
			return this;
		}

		public String searchText() {
			return ManualContent.fold(title + " " + group + " " + subtitle + " " + key);
		}
	}

	public static final class Category {
		public final String id;
		public final Component title;
		public final ItemStack icon;
		public final List<Entry> entries = new ArrayList<>();

		public Category(String id, String title, ItemStack icon) {
			this.id = id;
			this.title = Component.literal(title);
			this.icon = icon;
		}

		public Entry add(Entry e) {
			e.category = this;
			entries.add(e);
			return e;
		}
	}
}
