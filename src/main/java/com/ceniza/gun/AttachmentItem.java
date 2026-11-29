package com.ceniza.gun;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class AttachmentItem extends Item {
	private final AttachmentType type;

	public AttachmentItem(AttachmentType type, Properties properties) {
		super(properties);
		this.type = type;
	}

	public AttachmentType type() {
		return type;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.literal("Accesorio · " + AttachmentType.slotLabel(type.slot())).withStyle(ChatFormatting.GOLD));
		tooltip.add(Component.literal(type.description()).withStyle(ChatFormatting.GRAY));
		tooltip.add(Component.literal("Se monta en el banco de armero").withStyle(ChatFormatting.DARK_GRAY));
	}
}
