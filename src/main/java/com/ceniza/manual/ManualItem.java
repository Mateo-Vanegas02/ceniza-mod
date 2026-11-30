package com.ceniza.manual;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Manual de campo: clic derecho abre la guía del mod (la pantalla vive en el cliente). */
public class ManualItem extends Item {
	/** Lo rellena el cliente al arrancar: abre la pantalla del manual. */
	public static Runnable openHook;

	public ManualItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (level.isClientSide && openHook != null) {
			openHook.run();
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.literal("Armas, munición, mesas, zombis y mecánicas").withStyle(ChatFormatting.GRAY));
		tooltip.add(Component.literal("Clic derecho para leerlo · también con la tecla J").withStyle(ChatFormatting.DARK_GRAY));
	}
}
