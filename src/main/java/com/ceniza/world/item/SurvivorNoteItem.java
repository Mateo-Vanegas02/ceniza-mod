package com.ceniza.world.item;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.Level;

/** Nota arrugada: al leerla se desdobla en un libro escrito con el relato de un superviviente. */
public class SurvivorNoteItem extends Item {
	public SurvivorNoteItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!(player instanceof ServerPlayer sp)) {
			return InteractionResultHolder.success(stack);
		}
		SurvivorNotes.Note note = SurvivorNotes.NOTES.get(level.random.nextInt(SurvivorNotes.NOTES.size()));
		List<Filterable<Component>> pages = new ArrayList<>();
		for (String page : note.pages()) pages.add(Filterable.passThrough(Component.literal(page)));
		ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
		book.set(DataComponents.WRITTEN_BOOK_CONTENT,
			new WrittenBookContent(Filterable.passThrough(note.title()), note.author(), 3, pages, true));
		level.playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 0.9F);
		sp.awardStat(Stats.ITEM_USED.get(this));
		stack.shrink(1);
		if (stack.isEmpty()) {
			sp.setItemInHand(hand, book);
			sp.openItemGui(book, hand);
			return InteractionResultHolder.success(book);
		}
		if (!sp.getInventory().add(book)) sp.drop(book, false);
		return InteractionResultHolder.success(stack);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable("item.ceniza.survivor_note.desc").withStyle(ChatFormatting.GRAY));
	}
}
