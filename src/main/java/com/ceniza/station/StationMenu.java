package com.ceniza.station;

import java.util.ArrayList;
import java.util.List;

import com.ceniza.gun.AttachmentItem;
import com.ceniza.gun.AttachmentType;
import com.ceniza.gun.GunAttachments;
import com.ceniza.gun.GunCatalog;
import com.ceniza.gun.GunItem;
import com.ceniza.gun.GunStats;
import com.ceniza.gun.ModComponents;
import com.ceniza.gun.ModSounds;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Interfaz común de las tres mesas: lista de recetas a la izquierda, 6 huecos de ingredientes y resultado.
 * En el banco de armero, si pones un arma con accesorios se montan; un arma sola se desmonta.
 */
public class StationMenu extends AbstractContainerMenu {
	public static final int INPUTS = 6;
	public static final int RESULT = 6;
	public static final int INPUT_X = 104, INPUT_Y = 26, RESULT_X = 196, RESULT_Y = 35, INV_X = 43, INV_Y = 104;

	public final Station station;
	public final List<StationRecipe> recipes;
	private final ContainerLevelAccess access;
	/** Jugador que usa la mesa (para PlayerGunModifiers.canCraft). */
	private final Player owner;
	private final SimpleContainer input = new SimpleContainer(INPUTS) {
		@Override
		public void setChanged() {
			super.setChanged();
			StationMenu.this.slotsChanged(this);
		}
	};
	private final SimpleContainer result = new SimpleContainer(1);
	private final DataSlot selected = DataSlot.standalone();
	/** Accesorios que devuelve el desmontaje que se está mostrando. */
	private final List<ItemStack> returned = new ArrayList<>();
	private boolean attachMode;
	/** Qué hace el banco con lo que hay en los huecos: 1 montar, 2 desmontar accesorios, 3 mantenimiento, 4 despiezar. */
	private int benchMode;
	public static final int MODE_ATTACH = 1, MODE_DETACH = 2, MODE_MAINTAIN = 3, MODE_STRIP = 4;

	public StationMenu(Station station, int id, Inventory inv) {
		this(station, id, inv, ContainerLevelAccess.NULL);
	}

	public StationMenu(Station station, int id, Inventory inv, ContainerLevelAccess access) {
		super(ModStations.menuType(station), id);
		this.station = station;
		this.recipes = StationRecipes.forStation(station);
		this.access = access;
		this.owner = inv.player;
		selected.set(-1);
		for (int i = 0; i < INPUTS; i++) {
			addSlot(new Slot(input, i, INPUT_X + (i % 3) * 18, INPUT_Y + (i / 3) * 18));
		}
		addSlot(new Slot(result, 0, RESULT_X, RESULT_Y) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return false;
			}

			@Override
			public void onTake(Player p, ItemStack stack) {
				craft(p, stack);
				super.onTake(p, stack);
			}
		});
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				addSlot(new Slot(inv, col + row * 9 + 9, INV_X + col * 18, INV_Y + row * 18));
			}
		}
		for (int col = 0; col < 9; col++) {
			addSlot(new Slot(inv, col, INV_X + col * 18, INV_Y + 58));
		}
		addDataSlot(selected);
	}

	public int selectedIndex() {
		return selected.get();
	}

	public StationRecipe selectedRecipe() {
		int s = selected.get();
		return s >= 0 && s < recipes.size() ? recipes.get(s) : null;
	}

	public boolean isAttachMode() {
		return attachMode;
	}

	public int benchMode() {
		return benchMode;
	}

	/** Botón = índice de receta: la selecciona y coloca los ingredientes que tengas. */
	@Override
	public boolean clickMenuButton(Player p, int id) {
		if (id < 0 || id >= recipes.size()) {
			return false;
		}
		selected.set(id);
		if (!p.level().isClientSide) {
			autofill(p, recipes.get(id));
		}
		updateResult();
		return true;
	}

	private void autofill(Player p, StationRecipe recipe) {
		// Devuelve lo que no sirve y trae lo que falta del inventario.
		for (int i = 0; i < INPUTS; i++) {
			ItemStack s = input.getItem(i);
			if (!s.isEmpty() && recipe.ingredients().stream().noneMatch(ing -> s.is(ing.item()))) {
				p.getInventory().placeItemBackInInventory(input.removeItemNoUpdate(i));
			}
		}
		for (StationRecipe.Ingredient ing : recipe.ingredients()) {
			Item item = ing.item();
			int have = count(item);
			int need = ing.count() - have;
			Inventory inv = p.getInventory();
			for (int k = 0; k < inv.items.size() && need > 0; k++) {
				ItemStack s = inv.items.get(k);
				if (s.is(item) && !(s.getItem() instanceof GunItem)) {
					int n = Math.min(need, s.getCount());
					ItemStack moved = s.split(n);
					if (!insert(moved)) {
						inv.placeItemBackInInventory(moved);
						break;
					}
					need -= n;
				}
			}
		}
		input.setChanged();
	}

	private boolean insert(ItemStack stack) {
		for (int i = 0; i < INPUTS && !stack.isEmpty(); i++) {
			ItemStack s = input.getItem(i);
			if (s.isEmpty()) {
				input.setItem(i, stack.copy());
				stack.setCount(0);
			} else if (ItemStack.isSameItemSameComponents(s, stack) && s.getCount() < s.getMaxStackSize()) {
				int n = Math.min(stack.getCount(), s.getMaxStackSize() - s.getCount());
				s.grow(n);
				stack.shrink(n);
			}
		}
		return stack.isEmpty();
	}

	private int count(Item item) {
		int c = 0;
		for (int i = 0; i < INPUTS; i++) {
			if (input.getItem(i).is(item)) c += input.getItem(i).getCount();
		}
		return c;
	}

	@Override
	public void slotsChanged(Container container) {
		if (container == input) {
			updateResult();
		}
		super.slotsChanged(container);
	}

	private void updateResult() {
		returned.clear();
		attachMode = false;
		benchMode = 0;
		ItemStack out = ItemStack.EMPTY;
		if (station == Station.GUNSMITH_BENCH) {
			out = attachmentResult();
		}
		if (!attachMode) {
			StationRecipe r = selectedRecipe();
			if (r != null && matches(r)
				&& com.ceniza.gun.PlayerGunModifiers.allowsCraft(owner, ResourceLocation.parse(r.resultId()))) {
				out = r.result();
			}
		}
		result.setItem(0, out);
		broadcastChanges();
	}

	/** Montar o desmontar accesorios. Devuelve EMPTY si no hay un arma en los huecos. */
	private ItemStack attachmentResult() {
		ItemStack gunStack = ItemStack.EMPTY;
		ItemStack kit = ItemStack.EMPTY;
		List<AttachmentType> adding = new ArrayList<>();
		for (int i = 0; i < INPUTS; i++) {
			ItemStack s = input.getItem(i);
			if (s.isEmpty()) continue;
			if (s.getItem() instanceof GunItem) {
				if (!gunStack.isEmpty()) {
					attachMode = true;
					return ItemStack.EMPTY;
				}
				gunStack = s;
			} else if (s.getItem() instanceof AttachmentItem a) {
				adding.add(a.type());
			} else if (s.is(com.ceniza.gun.ModGuns.CLEANING_KIT) && kit.isEmpty()) {
				kit = s;
			} else {
				return ItemStack.EMPTY;
			}
		}
		if (gunStack.isEmpty()) {
			return ItemStack.EMPTY;
		}
		attachMode = true;
		GunItem gun = (GunItem) gunStack.getItem();
		GunAttachments current = gunStack.getOrDefault(ModComponents.ATTACHMENTS, GunAttachments.EMPTY);
		ItemStack out = gunStack.copyWithCount(1);
		if (!kit.isEmpty()) {
			// Mantenimiento completo: arma + kit = 100 %. El kit gasta 2 usos.
			if (!adding.isEmpty() || (GunItem.condition(gunStack) >= 1.0F && !GunItem.jammed(gunStack))) {
				return ItemStack.EMPTY;
			}
			benchMode = MODE_MAINTAIN;
			GunItem.setCondition(out, 1.0F);
			out.remove(ModComponents.JAMMED);
			ItemStack used = kit.copyWithCount(1);
			used.setDamageValue(used.getDamageValue() + 2);
			if (used.getDamageValue() < used.getMaxDamage()) returned.add(used);
			return out;
		}
		if (adding.isEmpty() && current.isEmpty()) {
			return stripResult(gunStack, gun);
		}
		if (adding.isEmpty()) {
			benchMode = MODE_DETACH;
			for (String id : current.bySlot().values()) {
				returned.add(new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("ceniza", id))));
			}
			out.remove(ModComponents.ATTACHMENTS);
		} else {
			benchMode = MODE_ATTACH;
			GunAttachments next = current;
			int usedSlots = 0;
			for (AttachmentType a : adding) {
				if (!a.fits(gun.type()) || (usedSlots & a.slot()) != 0) {
					return ItemStack.EMPTY;
				}
				usedSlots |= a.slot();
				String old = current.bySlot().get(AttachmentType.slotName(a.slot()));
				if (old != null) {
					returned.add(new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("ceniza", old))));
				}
				next = next.with(a);
			}
			out.set(ModComponents.ATTACHMENTS, next);
		}
		// Si el cargador encoge, las balas sobrantes vuelven al jugador.
		int mag = GunStats.of(out).magazine;
		int loaded = GunItem.loadedAmmo(out);
		if (loaded > mag) {
			out.set(ModComponents.LOADED_AMMO, mag);
			ItemStack extra = new ItemStack(gun.type().ammo(), (loaded - mag) / gun.type().roundsPerItem());
			if (!extra.isEmpty()) returned.add(extra);
		}
		return out;
	}

	/**
	 * Despiezar un arma sin accesorios: devuelve las piezas de su receta del banco de armero.
	 * Si está por debajo del 50 %, el cañón está gastado y se pierde. La munición cargada vuelve.
	 */
	private ItemStack stripResult(ItemStack gunStack, GunItem gun) {
		String id = "ceniza:" + gun.type().id();
		StationRecipe recipe = null;
		for (StationRecipe r : StationRecipes.forStation(Station.GUNSMITH_BENCH)) {
			if (r.resultId().equals(id)) {
				recipe = r;
				break;
			}
		}
		if (recipe == null) {
			return ItemStack.EMPTY;
		}
		boolean worn = GunItem.condition(gunStack) < 0.5F;
		List<ItemStack> parts = new ArrayList<>();
		for (StationRecipe.Ingredient ing : recipe.ingredients()) {
			if (!ing.itemId().startsWith("ceniza:")) continue;
			if (worn && ing.itemId().contains("barrel")) continue;
			parts.add(new ItemStack(ing.item(), ing.count()));
		}
		if (parts.isEmpty()) {
			return ItemStack.EMPTY;
		}
		int loaded = GunItem.loadedAmmo(gunStack);
		if (loaded > 0 && gun.type().roundsPerItem() > 0) {
			ItemStack ammo = new ItemStack(gun.type().ammo(), loaded / gun.type().roundsPerItem());
			if (!ammo.isEmpty()) returned.add(ammo);
		}
		benchMode = MODE_STRIP;
		for (int i = 1; i < parts.size(); i++) returned.add(parts.get(i));
		return parts.get(0);
	}

	/** Piezas extra que se devolverán al coger el resultado (para mostrarlas en la interfaz). */
	public List<ItemStack> returnedPreview() {
		return returned;
	}

	private boolean matches(StationRecipe r) {
		for (StationRecipe.Ingredient ing : r.ingredients()) {
			if (count(ing.item()) < ing.count()) {
				return false;
			}
		}
		return true;
	}

	/** Gasta los ingredientes del resultado que se acaba de coger. */
	private void craft(Player p, ItemStack taken) {
		if (attachMode) {
			for (int i = 0; i < INPUTS; i++) {
				input.removeItemNoUpdate(i);
			}
			if (!p.level().isClientSide) {
				for (ItemStack r : returned) {
					p.getInventory().placeItemBackInInventory(r.copy());
				}
				p.level().playSound(null, p.blockPosition(), ModSounds.ATTACH, SoundSource.PLAYERS, 0.8F, 1.0F);
			}
		} else {
			StationRecipe r = selectedRecipe();
			if (r == null) return;
			if (p instanceof net.minecraft.server.level.ServerPlayer sp) {
				// Bonus de calidad (especialidades): unidades extra en recetas apilables.
				float bonus = com.ceniza.gun.PlayerGunModifiers.qualityBonus(sp);
				if (bonus > 0 && taken.isStackable()) {
					float raw = taken.getCount() * bonus;
					int extra = (int) raw + (sp.getRandom().nextFloat() < raw - (int) raw ? 1 : 0);
					if (extra > 0) sp.getInventory().placeItemBackInInventory(taken.copyWithCount(extra));
				}
				com.ceniza.gun.GunEvents.CRAFT.invoker().onCraft(sp, station, taken.copy());
			}
			for (StationRecipe.Ingredient ing : r.ingredients()) {
				int left = ing.count();
				for (int i = 0; i < INPUTS && left > 0; i++) {
					ItemStack s = input.getItem(i);
					if (s.is(ing.item())) {
						int n = Math.min(left, s.getCount());
						s.shrink(n);
						left -= n;
					}
				}
			}
		}
		input.setChanged();
	}

	@Override
	public ItemStack quickMoveStack(Player p, int index) {
		Slot slot = slots.get(index);
		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = slot.getItem();
		ItemStack copy = stack.copy();
		int invStart = RESULT + 1, invEnd = slots.size();
		if (index == RESULT) {
			if (!moveItemStackTo(stack, invStart, invEnd, true)) {
				return ItemStack.EMPTY;
			}
			slot.onTake(p, copy);
			return ItemStack.EMPTY;
		} else if (index < INPUTS) {
			if (!moveItemStackTo(stack, invStart, invEnd, false)) {
				return ItemStack.EMPTY;
			}
		} else if (!moveItemStackTo(stack, 0, INPUTS, false)) {
			return ItemStack.EMPTY;
		}
		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}
		return copy;
	}

	@Override
	public void removed(Player p) {
		super.removed(p);
		access.execute((level, pos) -> clearContainer(p, input));
	}

	@Override
	public boolean stillValid(Player p) {
		return stillValid(access, p, ModStations.block(station));
	}
}
