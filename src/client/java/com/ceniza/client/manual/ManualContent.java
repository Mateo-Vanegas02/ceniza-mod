package com.ceniza.client.manual;

import java.io.Reader;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.ceniza.Ceniza;
import com.ceniza.client.manual.ManualPage.Category;
import com.ceniza.client.manual.ManualPage.Entry;
import com.ceniza.gun.AttachmentType;
import com.ceniza.gun.GunCatalog;
import com.ceniza.gun.GunItem;
import com.ceniza.gun.GunType;
import com.ceniza.gun.ModGuns;
import com.ceniza.manual.ModManual;
import com.ceniza.skill.Branch;
import com.ceniza.skill.Profession;
import com.ceniza.skill.RecipeGates;
import com.ceniza.skill.SkillLevels;
import com.ceniza.skill.SkillNode;
import com.ceniza.station.ModStations;
import com.ceniza.station.Station;
import com.ceniza.station.StationRecipe;
import com.ceniza.station.StationRecipes;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * Construye todo el manual. Los NÚMEROS salen del propio código (GunCatalog, StationRecipes, atributos
 * de los zombis, recetas cargadas), así que las armas, accesorios o zombis nuevos aparecen solos.
 * Los TEXTOS (guías, descripciones, consejos) están en assets/ceniza/manual/manual.json.
 */
public final class ManualContent {
	public final List<Category> categories = new ArrayList<>();
	public final Map<String, Entry> byKey = new LinkedHashMap<>();
	private final JsonObject texts;
	/** Recetas de la mesa de trabajo normal (las del mod), por id del resultado. */
	private final List<CraftRecipe> crafting = new ArrayList<>();

	private record CraftRecipe(List<ItemStack> ingredients, ItemStack result) {
	}

	private ManualContent() {
		this.texts = loadTexts();
		loadCraftingRecipes();
		Category start = cat("start", "Primeros pasos", stack(ModManual.FIELD_MANUAL));
		Category weapons = cat("weapons", "Armas", stack(ModGuns.GUNS.get("assault_rifle")));
		Category ammo = cat("ammo", "Munición", stack(ModGuns.AMMO.get("ammo_9mm")));
		Category attachments = cat("attachments", "Accesorios", stack(ModGuns.ATTACHMENTS.get("red_dot")));
		Category parts = cat("parts", "Piezas y materiales", stack(ModGuns.PARTS.get("rifle_receiver")));
		Category stations = cat("stations", "Mesas de trabajo", stack(ModStations.item(Station.GUNSMITH_BENCH)));
		Category zombies = cat("zombies", "Zombis", new ItemStack(Items.ZOMBIE_HEAD));
		Category skills = cat("skills", "Especialidades", new ItemStack(Items.EXPERIENCE_BOTTLE));
		Category mechanics = cat("mechanics", "Mecánicas", stack(ModGuns.CLEANING_KIT));

		guides(start, "start");
		buildWeapons(weapons);
		buildAmmo(ammo);
		buildAttachments(attachments);
		buildParts(parts);
		buildStations(stations);
		buildZombies(zombies);
		guides(skills, "skills");
		buildSkills(skills);
		guides(mechanics, "mechanics");

		for (Category c : categories) {
			for (Entry e : c.entries) byKey.putIfAbsent(e.key, e);
		}
	}

	public static ManualContent build() {
		return new ManualContent();
	}

	// ------------------------------------------------------------------ textos

	private static JsonObject loadTexts() {
		try {
			Optional<Resource> res = Minecraft.getInstance().getResourceManager().getResource(Ceniza.id("manual/manual.json"));
			if (res.isPresent()) {
				try (Reader reader = res.get().openAsReader()) {
					return JsonParser.parseReader(reader).getAsJsonObject();
				}
			}
		} catch (Exception e) {
			Ceniza.LOGGER.error("No se pudo leer manual/manual.json", e);
		}
		return new JsonObject();
	}

	private JsonObject section(String name) {
		return texts.has(name) && texts.get(name).isJsonObject() ? texts.getAsJsonObject(name) : new JsonObject();
	}

	/** Añade las líneas de texto de un JSON (array de strings) con el formato del manual. */
	private void addLines(Entry e, JsonElement lines) {
		if (lines == null) return;
		if (lines.isJsonPrimitive()) {
			addLine(e, lines.getAsString());
			return;
		}
		if (lines.isJsonArray()) {
			for (JsonElement l : lines.getAsJsonArray()) addLine(e, l.getAsString());
		}
	}

	/**
	 * Formato de cada línea: "# Título" = subtítulo, "- texto" = viñeta, "@items id id" = fila de objetos,
	 * "" = espacio. {key:key.ceniza.reload} se cambia por la tecla configurada.
	 */
	private void addLine(Entry e, String raw) {
		String line = keys(raw);
		if (line.isBlank()) {
			e.space();
		} else if (line.startsWith("# ")) {
			e.heading(line.substring(2));
		} else if (line.startsWith("- ")) {
			e.bullet(line.substring(2));
		} else if (line.startsWith("@items ")) {
			List<ItemStack> stacks = new ArrayList<>();
			for (String id : line.substring(7).trim().split("\\s+")) {
				ItemStack s = stackOf(id, 1);
				if (!s.isEmpty()) stacks.add(s);
			}
			e.items(stacks);
		} else {
			e.text(line);
		}
	}

	private static String keys(String line) {
		int i;
		while ((i = line.indexOf("{key:")) >= 0) {
			int end = line.indexOf('}', i);
			if (end < 0) break;
			String name = line.substring(i + 5, end);
			line = line.substring(0, i) + "§6[" + keyName(name) + "]§r" + line.substring(end + 1);
		}
		return line;
	}

	private static String keyName(String mapping) {
		for (KeyMapping k : Minecraft.getInstance().options.keyMappings) {
			if (k.getName().equals(mapping)) return k.getTranslatedKeyMessage().getString().toUpperCase(Locale.ROOT);
		}
		return "?";
	}

	private void guides(Category c, String category) {
		if (!texts.has("guides")) return;
		for (JsonElement el : texts.getAsJsonArray("guides")) {
			JsonObject g = el.getAsJsonObject();
			if (!category.equals(str(g, "category", ""))) continue;
			Entry e = c.add(new Entry("guide:" + str(g, "id", "?"), str(g, "title", "?"), str(g, "subtitle", ""),
				stackOf(str(g, "icon", "minecraft:book"), 1), str(g, "group", "")));
			addLines(e, g.get("text"));
		}
	}

	// ------------------------------------------------------------------ armas

	private void buildWeapons(Category c) {
		JsonObject extra = section("weapons");
		for (GunItem gun : ModGuns.GUNS.values()) {
			GunType t = gun.type();
			String id = BuiltInRegistries.ITEM.getKey(gun).toString();
			Entry e = c.add(new Entry(id, name(gun), className(t.gunClass()) + " · " + tierName(t.tier()), gun.loadedStack(), classGroup(t.gunClass())));
			addLines(e, extra.get(t.id()));

			e.heading("Estadísticas");
			float total = t.damage() * t.pellets();
			e.stat("Daño por disparo", t.pellets() > 1 ? t.pellets() + " × " + GunItem.fmt(t.damage()) + " = " + GunItem.fmt(total) : GunItem.fmt(total), total / 35.0F);
			e.stat("Cadencia", t.rpm() + " disp./min", Math.min(1.0F, t.rpm() / 1200.0F));
			e.stat("Cargador", t.magazine() + (t.projectile() == GunType.Projectile.FLAME ? " cargas" : " balas"), Math.min(1.0F, t.magazine() / 100.0F));
			e.stat("Alcance", GunItem.fmt((float) t.range()) + " bloques", (float) Math.min(1.0, t.range() / 250.0));
			e.stat("Retroceso", level(t.recoilVertical() / 6.0F, "muy bajo", "bajo", "medio", "alto", "muy alto"), Math.min(1.0F, t.recoilVertical() / 6.0F));
			float aim = 1.0F / (1.0F + t.aimSpread());
			e.stat("Precisión apuntando", level(aim, "muy baja", "baja", "media", "alta", "muy alta"), aim);
			float hip = 1.0F / (1.0F + t.hipSpread() / 2.0F);
			e.stat("Precisión desde cadera", level(hip, "muy baja", "baja", "media", "alta", "muy alta"), hip);
			String reload = seconds(t.reloadTicks()) + (t.reloadPerShell() ? " por cartucho" : "");
			e.stat("Recarga", reload, -1);
			e.stat("Ruido (atrae zombis)", GunItem.fmt((float) t.noiseRadius()) + " bloques", (float) Math.min(1.0, t.noiseRadius() / 80.0));
			e.stat("Tiro a la cabeza", "× " + GunItem.fmt(t.headshotMultiplier()), -1);
			e.stat("Vida útil", t.lifeShots() + " disparos", Math.min(1.0F, t.lifeShots() / 4000.0F));
			if (t.isHitscan()) e.stat("Velocidad de bala", GunItem.fmt(t.velocity() * 20.0F) + " bloques/s", -1);
			e.stat("Acción", actionName(t.action()), -1);
			List<String> modes = new ArrayList<>();
			for (int m : new int[] {GunType.SEMI, GunType.BURST, GunType.AUTO}) {
				if (t.hasMode(m)) modes.add(GunItem.modeName(t, m));
			}
			e.stat("Modos de fuego", String.join(", ", modes), -1);

			List<String> notes = new ArrayList<>();
			if (t.nativeScope() > 0) notes.add("Mira integrada de " + t.nativeScope() + " aumentos, puesta a cero a " + t.zeroDistance() + " bloques.");
			if (t.heavy()) notes.add("Pesada: te ralentiza un " + (t.needsBrace() || t.spinUpTicks() > 0 ? 30 : 15) + " % mientras la llevas en la mano.");
			if (t.needsBrace()) notes.add("Hay que agacharse para dispararla: de pie la dispersión se multiplica por 4.");
			if (t.spinUpTicks() > 0) notes.add("Los cañones tardan " + seconds(t.spinUpTicks()) + " en girar antes de disparar.");
			if (t.isDrawn()) {
				notes.add(t.projectile() == GunType.Projectile.ARROW
					? "Mantén clic derecho para tensar (" + seconds(t.drawTicks()) + " a tope) y suelta para disparar."
					: "Mantén clic derecho para montarla (" + seconds(t.drawTicks()) + ") y dispara con clic izquierdo.");
			}
			switch (t.projectile()) {
				case GRENADE -> notes.add("Granada: rebota y explota; rompe bloques si mobGriefing está activado.");
				case ROCKET -> notes.add("Cohete: explosión grande; cuidado con el chorro trasero.");
				case FLAME -> notes.add("Lanza un cono de fuego de unos 8 bloques que prende todo lo que toca.");
				case FLARE -> notes.add("La bengala ilumina y atrae a los zombis hacia donde cae.");
				case HARPOON -> notes.add("El arpón es un proyectil pesado: cae rápido, apunta algo alto.");
				default -> {
				}
			}
			if (!notes.isEmpty()) {
				e.heading("A tener en cuenta");
				notes.forEach(e::bullet);
			}

			e.heading("Munición");
			Item ammo = t.ammo();
			if (ammo != null && ammo != Items.AIR) {
				e.items(List.of(new ItemStack(ammo, Math.max(1, t.roundsPerItem()))));
				e.text("§7" + name(ammo) + (t.roundsPerItem() > 1 ? " · cada unidad da " + t.roundsPerItem() + " cargas" : ""));
			}

			List<ItemStack> fits = new ArrayList<>();
			Set<String> slots = new LinkedHashSet<>();
			for (AttachmentType a : GunCatalog.ATTACHMENTS) {
				if (a.fits(t)) {
					Item item = ModGuns.ATTACHMENTS.get(a.id());
					if (item != null) fits.add(new ItemStack(item));
					slots.add(AttachmentType.slotLabel(a.slot()));
				}
			}
			e.heading("Accesorios compatibles");
			if (fits.isEmpty()) {
				e.text("§7No admite accesorios.");
			} else {
				e.text("§7Ranuras: " + String.join(", ", slots) + ". Se montan en el banco de armero.");
				e.items(fits);
			}

			e.heading("Cómo conseguirla");
			howToGet(e, gun);
			e.bullet(switch (t.tier()) {
				case "imp" -> "Aparece a veces en cofres civiles (aldeas, minas, naufragios, templos).";
				case "civ" -> "Cofres civiles y, con menos frecuencia, militares.";
				case "mil" -> "Cofres militares: puestos de saqueadores, mansiones, fortalezas, ciudades antiguas.";
				default -> "Muy rara: solo en cofres militares.";
			});
			e.bullet("En el banco de armero, un arma sola se despieza y devuelve parte de sus piezas.");
		}
	}

	// ------------------------------------------------------------------ munición

	private void buildAmmo(Category c) {
		JsonObject extra = section("ammo");
		Set<String> civil = new LinkedHashSet<>();
		for (GunType t : GunCatalog.GUNS) {
			if (!(t.tier().equals("mil") || t.tier().equals("esp"))) civil.add(t.ammoId());
		}
		for (GunCatalog.AmmoDef a : GunCatalog.AMMO) {
			Item item = ModGuns.AMMO.get(a.id());
			if (item == null) continue;
			String id = BuiltInRegistries.ITEM.getKey(item).toString();
			boolean special = a.id().startsWith("ammo_") || a.id().startsWith("shell_") ? false : true;
			Entry e = c.add(new Entry(id, name(item), a.caliber(), new ItemStack(item), special ? "Especial" : "Balas y cartuchos"));
			addLines(e, extra.get(a.id()));
			e.heading("Datos");
			e.stat("Calibre", a.caliber(), -1);
			e.stat("Daño", a.pellets() > 1 ? a.pellets() + " perdigones × " + GunItem.fmt(a.damage()) : GunItem.fmt(a.damage()), Math.min(1.0F, a.damage() * a.pellets() / 35.0F));
			e.stat("Se apila hasta", Integer.toString(a.stack()), -1);
			List<ItemStack> users = new ArrayList<>();
			for (GunItem g : ModGuns.GUNS.values()) {
				if (g.type().ammoId().equals(id)) users.add(g.loadedStack());
			}
			e.heading("La usan");
			if (users.isEmpty()) e.text("§7Ninguna arma por ahora.");
			e.items(users);
			e.heading("Cómo conseguirla");
			howToGet(e, item);
			e.bullet(civil.contains(id) ? "Cofres civiles y militares." : "Solo en cofres militares.");
		}
	}

	// ------------------------------------------------------------------ accesorios

	private void buildAttachments(Category c) {
		JsonObject extra = section("attachments");
		for (AttachmentType a : GunCatalog.ATTACHMENTS) {
			Item item = ModGuns.ATTACHMENTS.get(a.id());
			if (item == null) continue;
			String id = BuiltInRegistries.ITEM.getKey(item).toString();
			Entry e = c.add(new Entry(id, name(item), "Ranura: " + AttachmentType.slotLabel(a.slot()), new ItemStack(item), AttachmentType.slotLabel(a.slot())));
			if (a.description() != null && !a.description().isBlank()) e.text(a.description());
			addLines(e, extra.get(a.id()));

			e.heading("Efectos");
			int before = e.blocks.size();
			if (a.zoom() < 1.0F) e.bullet("Zoom al apuntar: " + GunItem.fmt(1.0F / a.zoom()) + "x");
			effect(e, "Dispersión apuntando", a.aimSpread(), false);
			effect(e, "Dispersión desde la cadera", a.spread(), false);
			effect(e, "Velocidad al apuntar", a.aimSpeed(), true);
			effect(e, "Retroceso vertical", a.recoilVertical(), false);
			effect(e, "Retroceso lateral", a.recoilHorizontal(), false);
			effect(e, "Ruido", a.noise(), false);
			effect(e, "Daño", a.damage(), true);
			effect(e, "Alcance", a.range(), true);
			effect(e, "Capacidad del cargador", a.magazine(), true);
			effect(e, "Tiempo de recarga", a.reload(), false);
			effect(e, "Retroceso agachado", a.braced(), false);
			if (a.scope()) e.bullet("§bVisor a pantalla completa con retícula.");
			if (a.quiet()) e.bullet("§aSilencia el disparo y quita el fogonazo.");
			if (a.hidesFlash()) e.bullet("§aOculta el fogonazo.");
			if (e.blocks.size() == before) e.bullet("§7Sin efectos numéricos.");

			e.heading("Compatible con");
			List<String> classes = new ArrayList<>();
			for (String cl : a.classes()) classes.add(className(cl));
			e.text("§7" + (classes.isEmpty() ? "Cualquier arma con ranura de " + AttachmentType.slotLabel(a.slot()).toLowerCase(Locale.ROOT) : String.join(", ", classes)) + ".");
			List<ItemStack> guns = new ArrayList<>();
			for (GunItem g : ModGuns.GUNS.values()) {
				if (a.fits(g.type())) guns.add(g.loadedStack());
			}
			e.items(guns);
			e.heading("Cómo conseguirlo");
			howToGet(e, item);
			e.bullet(a.scope() || a.quiet() || a.id().equals("drum_mag")
				? "Raro: solo en cofres militares." : "Cofres civiles y militares.");
			e.bullet("Para montarlo: banco de armero con el arma y el accesorio en los huecos.");
		}
	}

	private static void effect(Entry e, String label, float mult, boolean higherIsBetter) {
		if (Math.abs(mult - 1.0F) < 0.001F || mult >= 8.9F) return;
		int pct = Math.round((mult - 1.0F) * 100.0F);
		boolean good = higherIsBetter == (pct > 0);
		e.bullet((good ? "§a" : "§c") + label + " " + (pct > 0 ? "+" : "−") + Math.abs(pct) + " %");
	}

	// ------------------------------------------------------------------ piezas

	private void buildParts(Category c) {
		JsonObject extra = section("parts");
		List<Item> items = new ArrayList<>(ModGuns.PARTS.values());
		items.add(ModGuns.CLEANING_KIT);
		for (Item item : items) {
			if (item == null) continue;
			ResourceLocation rl = BuiltInRegistries.ITEM.getKey(item);
			String id = rl.toString();
			boolean material = rl.getPath().equals("casing") || rl.getPath().equals("primer") || rl.getPath().equals("refined_powder")
				|| rl.getPath().equals("iron_pipe") || rl.getPath().equals("simple_mechanism") || rl.getPath().equals("cleaning_kit");
			Entry e = c.add(new Entry(id, name(item), material ? "Material" : "Pieza de arma", new ItemStack(item), material ? "Materiales" : "Piezas de arma"));
			addLines(e, extra.get(rl.getPath()));
			e.heading("Cómo conseguirla");
			howToGet(e, item);
			if (item != ModGuns.CLEANING_KIT) {
				boolean mil = rl.getPath().contains("heavy") || rl.getPath().equals("fire_selector") || rl.getPath().equals("polymer_stock");
				e.bullet(mil ? "Botín: solo en cofres militares." : "Botín: cofres civiles y militares.");
				e.bullet("También sale al despiezar armas en el banco de armero.");
			}
			List<ItemStack> uses = usesOf(item);
			if (!uses.isEmpty()) {
				e.heading("Se usa para fabricar");
				e.items(uses);
			}
		}
	}

	// ------------------------------------------------------------------ mesas

	private void buildStations(Category c) {
		JsonObject extra = section("stations");
		for (Station s : Station.values()) {
			Item item = ModStations.item(s);
			String id = BuiltInRegistries.ITEM.getKey(item).toString();
			List<StationRecipe> recipes = StationRecipes.forStation(s);
			Entry e = c.add(new Entry(id, name(item), recipes.size() + " recetas", new ItemStack(item), "Mesas"));
			addLines(e, extra.get(s.id));
			e.heading("Cómo fabricarla");
			howToGet(e, item);
			e.heading("Qué fabrica");
			List<ItemStack> results = new ArrayList<>();
			for (StationRecipe r : recipes) results.add(r.result());
			e.items(results);
			e.text("§7Haz clic en un objeto para ver su receta exacta.");
		}
	}

	// ------------------------------------------------------------------ zombis

	@SuppressWarnings("unchecked")
	private void buildZombies(Category c) {
		JsonObject extra = section("zombies");
		List<Entry> common = new ArrayList<>(), mutations = new ArrayList<>();
		for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
			ResourceLocation rl = BuiltInRegistries.ENTITY_TYPE.getKey(type);
			if (!rl.getNamespace().equals(Ceniza.MOD_ID) || type.getCategory() != MobCategory.MONSTER) continue;
			JsonObject info = extra.has(rl.getPath()) ? extra.getAsJsonObject(rl.getPath()) : new JsonObject();
			String key = type.getDescriptionId();
			String title = I18n.exists(key) ? I18n.get(key) : str(info, "name", rl.getPath());
			SpawnEggItem egg = SpawnEggItem.byId(type);
			String group = str(info, "group", "Comunes");
			Entry e = new Entry("entity:" + rl, title, str(info, "subtitle", group), egg != null ? new ItemStack(egg) : new ItemStack(Items.ZOMBIE_HEAD), group);
			addLines(e, info.get("text"));
			if (DefaultAttributes.hasSupplier(type)) {
				AttributeSupplier sup = DefaultAttributes.getSupplier((EntityType<? extends LivingEntity>) type);
				e.heading("Estadísticas (dificultad normal)");
				double hp = attr(sup, Attributes.MAX_HEALTH);
				e.stat("Vida", GunItem.fmt((float) hp) + " · " + GunItem.fmt((float) hp / 2.0F) + " ❤", (float) Math.min(1.0, hp / 90.0));
				double dmg = attr(sup, Attributes.ATTACK_DAMAGE);
				if (dmg > 0) e.stat("Daño del golpe", GunItem.fmt((float) dmg) + " · " + GunItem.fmt((float) dmg / 2.0F) + " ❤", (float) Math.min(1.0, dmg / 12.0));
				double speed = attr(sup, Attributes.MOVEMENT_SPEED);
				e.stat("Velocidad", level((float) (speed / 0.4), "muy lento", "lento", "normal", "rápido", "muy rápido") + (attr(sup, Attributes.FLYING_SPEED) > 0 ? " · vuela" : ""), (float) Math.min(1.0, speed / 0.4));
				double armor = attr(sup, Attributes.ARMOR);
				e.stat("Armadura", GunItem.fmt((float) armor), (float) Math.min(1.0, armor / 10.0));
				double follow = attr(sup, Attributes.FOLLOW_RANGE);
				e.stat("Te detecta a", GunItem.fmt((float) follow) + " bloques", (float) Math.min(1.0, follow / 64.0));
				double kb = attr(sup, Attributes.KNOCKBACK_RESISTANCE);
				if (kb > 0) e.stat("Resistencia al empuje", Math.round(kb * 100) + " %", (float) kb);
				if (info.has("xp")) e.stat("Experiencia", info.get("xp").getAsString(), -1);
			}
			if (info.has("hit")) {
				e.heading("Al golpearte");
				addLines(e, info.get("hit"));
			}
			if (info.has("tips")) {
				e.heading("Cómo enfrentarlo");
				addLines(e, info.get("tips"));
			}
			if (info.has("loot")) {
				e.heading("Botín");
				addLines(e, info.get("loot"));
			}
			e.heading("Aparición");
			e.bullet("Solo de noche en el Mundo Superior (sustituye al zombi normal).");
			e.bullet("Arde al salir el sol.");
			if (info.has("rarity")) e.bullet(info.get("rarity").getAsString());
			(group.equals("Comunes") ? common : mutations).add(e);
		}
		JsonElement intro = section("zombies_intro").get("text");
		if (intro != null) {
			Entry overview = c.add(new Entry("guide:zombies", "El Moho Ceniza", "Qué son los infectados", new ItemStack(Items.ZOMBIE_HEAD), ""));
			addLines(overview, intro);
		}
		common.forEach(c::add);
		mutations.forEach(c::add);
	}


	// ------------------------------------------------------------------ especialidades

	private void buildSkills(Category c) {
		Entry how = c.add(new Entry("guide:skills_rules", "Niveles y puntos", "Reglas del árbol", new ItemStack(Items.EXPERIENCE_BOTTLE), "Cómo funciona"));
		how.text(keys("Cada rama sube de nivel con experiencia propia, ganada haciendo cosas de esa rama. Abre el árbol con {key:key.ceniza.skills} (o con /especialidades)."));
		how.heading("Experiencia por nivel");
		for (int l = 1; l <= SkillLevels.MAX_LEVEL; l++) {
			how.stat("Nivel " + l, String.format(Locale.ROOT, "%,d", SkillLevels.xpFor(l)).replace(',', '.') + " exp. total", (float) SkillLevels.xpFor(l) / SkillLevels.xpFor(SkillLevels.MAX_LEVEL));
		}
		how.heading("Reglas");
		how.bullet("Cada nivel da 1 punto para gastar en los nodos de esa rama (máximo nivel " + SkillLevels.MAX_LEVEL + ").");
		how.bullet("Solo 2 ramas pueden pasar del nivel " + SkillLevels.SECONDARY_CAP + ": elige tus especialidades principales.");
		int[] perTier = new int[SkillNode.Tier.values().length];
		for (SkillNode n : SkillNode.values()) if (n.branch == Branch.BALLISTICS) perTier[n.tier.ordinal()]++;
		how.bullet("Cada rama tiene " + perTier[0] + " nodos de Aprendiz, " + perTier[1] + " de Oficial y " + perTier[2] + " de Maestro.");
		how.bullet("Para abrir un nodo de Oficial necesitas 2 de Aprendiz de la misma rama; para uno de Maestro, 2 de Oficial.");
		how.bullet("De los nodos de Maestro solo puedes elegir uno por rama.");
		how.bullet("Nunca llegan los puntos para todo: hay que elegir.");

		Entry prof = c.add(new Entry("guide:professions", "Profesiones", "Lo que hacías antes de la plaga", new ItemStack(Items.NAME_TAG), "Cómo funciona"));
		prof.text("Al entrar por primera vez eliges profesión: empiezas con nivel " + Profession.START_LEVEL + " en su rama.");
		for (Profession p : Profession.values()) {
			prof.heading(p.title);
			prof.bullet("Rama: " + p.branch.title);
			prof.text("§7" + p.blurb);
		}

		for (Branch b : Branch.values()) {
			Entry e = c.add(new Entry("skill:" + b.id, b.title, b.blurb, branchIcon(b), "Ramas"));
			e.text(b.blurb);
			for (SkillNode.Tier tier : SkillNode.Tier.values()) {
				List<SkillNode> nodes = SkillNode.of(b, tier);
				if (nodes.isEmpty()) continue;
				e.heading(tier.title + (tier == SkillNode.Tier.MASTER ? " (solo uno)" : ""));
				for (SkillNode n : nodes) {
					e.text("§6" + n.title + "§r §7· nivel " + n.minLevel + " · " + n.cost + (n.cost == 1 ? " punto" : " puntos"));
					e.bullet(n.description);
				}
			}
			Map<Integer, List<ItemStack>> byLevel = new java.util.TreeMap<>();
			for (Map.Entry<ResourceLocation, RecipeGates.Gate> g : RecipeGates.all().entrySet()) {
				if (g.getValue().branch() != b) continue;
				ItemStack s = stackOf(g.getKey().toString(), 1);
				if (!s.isEmpty()) byLevel.computeIfAbsent(g.getValue().level(), k -> new ArrayList<>()).add(s);
			}
			if (!byLevel.isEmpty()) {
				e.heading("Recetas que desbloquea");
				byLevel.forEach((lvl, items) -> {
					e.text("§7Nivel " + lvl + ":");
					e.items(items);
				});
			}
		}
	}

	private static ItemStack branchIcon(Branch b) {
		Item item = switch (b) {
			case BALLISTICS -> ModGuns.GUNS.get("service_pistol");
			case ENGINEERING -> ModGuns.PARTS.get("rifle_receiver");
			case GENETICS -> Items.FERMENTED_SPIDER_EYE;
			case EXPLOSIVES -> Items.TNT;
			case MEDICINE -> Items.GOLDEN_APPLE;
			case SURVIVAL -> Items.LEATHER_BOOTS;
			default -> Items.BOOK;
		};
		return stack(item);
	}

	private static double attr(AttributeSupplier sup, Holder<Attribute> a) {
		return sup.hasAttribute(a) ? sup.getBaseValue(a) : 0.0;
	}

	// ------------------------------------------------------------------ recetas

	private void loadCraftingRecipes() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null) return;
		for (RecipeHolder<?> holder : mc.level.getRecipeManager().getRecipes()) {
			if (!holder.id().getNamespace().equals(Ceniza.MOD_ID) || holder.value().getType() != RecipeType.CRAFTING) continue;
			ItemStack result = holder.value().getResultItem(mc.level.registryAccess());
			if (result.isEmpty()) continue;
			Map<Item, Integer> counts = new LinkedHashMap<>();
			for (Ingredient ing : holder.value().getIngredients()) {
				ItemStack[] options = ing.getItems();
				if (ing.isEmpty() || options.length == 0) continue;
				counts.merge(options[0].getItem(), 1, Integer::sum);
			}
			List<ItemStack> ings = new ArrayList<>();
			counts.forEach((item, n) -> ings.add(new ItemStack(item, n)));
			crafting.add(new CraftRecipe(ings, result.copy()));
		}
	}

	/** Todas las recetas (mesas del mod y mesa de trabajo) que dan este objeto. */
	private void howToGet(Entry e, Item item) {
		boolean any = false;
		for (Station s : Station.values()) {
			for (StationRecipe r : StationRecipes.forStation(s)) {
				ItemStack res = r.result();
				if (res.getItem() != item) continue;
				List<ItemStack> ings = new ArrayList<>();
				for (StationRecipe.Ingredient i : r.ingredients()) ings.add(new ItemStack(i.item(), i.count()));
				e.blocks.add(new ManualPage.Recipe(name(ModStations.item(s)), ings, res));
				any = true;
			}
		}
		for (CraftRecipe r : crafting) {
			if (r.result().getItem() != item) continue;
			e.blocks.add(new ManualPage.Recipe("Mesa de trabajo", r.ingredients(), r.result()));
			any = true;
		}
		if (!any) e.bullet("§7No se fabrica: hay que encontrarlo.");
		RecipeGates.Gate gate = RecipeGates.gate(BuiltInRegistries.ITEM.getKey(item));
		if (any && gate != null) e.bullet("§6Requiere " + gate.branch().title + " nivel " + gate.level() + " para fabricarlo en las mesas.");
	}

	private List<ItemStack> usesOf(Item item) {
		Set<Item> out = new LinkedHashSet<>();
		for (Station s : Station.values()) {
			for (StationRecipe r : StationRecipes.forStation(s)) {
				for (StationRecipe.Ingredient i : r.ingredients()) {
					if (i.item() == item) out.add(r.result().getItem());
				}
			}
		}
		for (CraftRecipe r : crafting) {
			for (ItemStack i : r.ingredients()) {
				if (i.getItem() == item) out.add(r.result().getItem());
			}
		}
		List<ItemStack> list = new ArrayList<>();
		for (Item i : out) list.add(i instanceof GunItem g ? g.loadedStack() : new ItemStack(i));
		return list;
	}

	// ------------------------------------------------------------------ utilidades

	private Category cat(String id, String title, ItemStack icon) {
		Category c = new Category(id, title, icon);
		categories.add(c);
		return c;
	}

	private static ItemStack stack(Item item) {
		return item == null ? new ItemStack(Items.BOOK) : new ItemStack(item);
	}

	static ItemStack stackOf(String id, int count) {
		ResourceLocation rl = ResourceLocation.tryParse(id);
		if (rl == null || !BuiltInRegistries.ITEM.containsKey(rl)) return ItemStack.EMPTY;
		Item item = BuiltInRegistries.ITEM.get(rl);
		return item instanceof GunItem g ? g.loadedStack() : new ItemStack(item, count);
	}

	private static String name(Item item) {
		return new ItemStack(item).getHoverName().getString();
	}

	private static String str(JsonObject o, String key, String def) {
		return o.has(key) && o.get(key).isJsonPrimitive() ? o.get(key).getAsString() : def;
	}

	private static String seconds(int ticks) {
		return GunItem.fmt(ticks / 20.0F) + " s";
	}

	private static String level(float frac, String a, String b, String c, String d, String e) {
		if (frac < 0.2F) return a;
		if (frac < 0.4F) return b;
		if (frac < 0.6F) return c;
		if (frac < 0.8F) return d;
		return e;
	}

	static String className(String c) {
		return switch (c) {
			case "pis" -> "Pistola";
			case "smg" -> "Subfusil";
			case "esc" -> "Escopeta";
			case "asa" -> "Fusil de asalto";
			case "car" -> "Carabina / tirador";
			case "fra" -> "Francotirador";
			case "ame" -> "Ametralladora";
			case "lan" -> "Lanzador";
			default -> c;
		};
	}

	private static String classGroup(String c) {
		return switch (c) {
			case "pis" -> "Pistolas";
			case "smg" -> "Subfusiles";
			case "esc" -> "Escopetas";
			case "asa" -> "Fusiles de asalto";
			case "car" -> "Carabinas y tiradores";
			case "fra" -> "Francotiradores";
			case "ame" -> "Ametralladoras";
			case "lan" -> "Lanzadores y especiales";
			default -> c;
		};
	}

	private static String tierName(String t) {
		return switch (t) {
			case "imp" -> "Improvisada";
			case "civ" -> "Civil";
			case "mil" -> "Militar";
			case "esp" -> "Especial";
			default -> t;
		};
	}

	private static String actionName(GunType.Action a) {
		return switch (a) {
			case SEMI -> "Semiautomática";
			case PUMP -> "Corredera (bombeo)";
			case LEVER -> "Palanca";
			case BOLT -> "Cerrojo";
			case BREAK -> "Basculante";
			case SINGLE -> "Tiro único";
			case REVOLVER -> "Revólver / tambor";
		};
	}

	/** Minúsculas y sin tildes, para buscar. */
	public static String fold(String s) {
		String n = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		return n.toLowerCase(Locale.ROOT);
	}

	@SuppressWarnings("unused")
	private static List<String> asList(JsonArray a) {
		List<String> l = new ArrayList<>();
		a.forEach(x -> l.add(x.getAsString()));
		return l;
	}
}
