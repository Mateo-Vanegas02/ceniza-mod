package com.ceniza.world.block;

import com.ceniza.world.WorldBlocks;
import com.ceniza.world.WorldEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class LootContainerBlockEntity extends RandomizableContainerBlockEntity {
	private final LootContainerBlock.Kind kind;
	private NonNullList<ItemStack> items;

	public LootContainerBlockEntity(BlockPos pos, BlockState state) {
		super(WorldBlocks.LOOT_CONTAINER_BE, pos, state);
		this.kind = state.getBlock() instanceof LootContainerBlock b ? b.kind() : LootContainerBlock.Kind.SUPPLY_CRATE;
		this.items = NonNullList.withSize(kind.rows * 9, ItemStack.EMPTY);
	}

	/** Abre el contenedor y avisa a los sistemas de experiencia si es la primera vez que alguien lo saquea. */
	public void openFor(Player player) {
		boolean first = getLootTable() != null;
		player.openMenu(this);
		if (player instanceof ServerPlayer sp && !sp.isSpectator()) {
			WorldEvents.LOOT_OPENED.invoker().onLootOpened(sp, getBlockPos().immutable(), first);
		}
	}

	@Override
	protected Component getDefaultName() {
		return Component.translatable("block.ceniza." + kind.id);
	}

	@Override
	protected NonNullList<ItemStack> getItems() {
		return items;
	}

	@Override
	protected void setItems(NonNullList<ItemStack> items) {
		this.items = items;
	}

	@Override
	public int getContainerSize() {
		return kind.rows * 9;
	}

	@Override
	protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
		MenuType<ChestMenu> type = switch (kind.rows) {
			case 1 -> MenuType.GENERIC_9x1;
			case 2 -> MenuType.GENERIC_9x2;
			default -> MenuType.GENERIC_9x3;
		};
		return new ChestMenu(type, id, inventory, this, kind.rows);
	}

	@Override
	public void startOpen(Player player) {
		if (!player.isSpectator() && level != null) {
			level.playSound(null, getBlockPos(), openSound(), SoundSource.BLOCKS, 0.6F, 0.85F + level.random.nextFloat() * 0.2F);
		}
	}

	private SoundEvent openSound() {
		return switch (kind) {
			case SUPPLY_CRATE -> SoundEvents.BARREL_OPEN;
			case MEDICAL_CABINET, RUSTY_LOCKER -> SoundEvents.IRON_TRAPDOOR_OPEN;
			case SURVIVOR_REMAINS -> SoundEvents.BUNDLE_DROP_CONTENTS;
		};
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
		if (!tryLoadLootTable(tag)) {
			ContainerHelper.loadAllItems(tag, items, registries);
		}
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		if (!trySaveLootTable(tag)) {
			ContainerHelper.saveAllItems(tag, items, registries);
		}
	}
}
