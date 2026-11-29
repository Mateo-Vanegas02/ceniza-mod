package com.ceniza.gun;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class AmmoItem extends Item {
	private final String caliber;
	private final float damage;
	private final int pellets;

	public AmmoItem(Properties properties, String caliber, float damage, int pellets) {
		super(properties);
		this.caliber = caliber;
		this.damage = damage;
		this.pellets = pellets;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.literal("Calibre: " + caliber).withStyle(ChatFormatting.GRAY));
		String dmg = pellets > 1 ? pellets + " × " + GunItem.fmt(damage) : GunItem.fmt(damage);
		tooltip.add(Component.literal("Daño: " + dmg).withStyle(ChatFormatting.GRAY));
	}
}
