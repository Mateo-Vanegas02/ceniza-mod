package com.ceniza.world.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Bloque macizo de ruina (asfalto, hormigón, chapa oxidada...) que se mina rápido con su herramienta. */
public class RuinBlock extends Block {
	private final TagKey<Item> tool;

	public RuinBlock(TagKey<Item> tool, Properties properties) {
		super(properties);
		this.tool = tool;
	}

	@Override
	protected MapCodec<? extends Block> codec() {
		return simpleCodec(p -> new RuinBlock(tool, p));
	}

	@Override
	protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
		return Mining.adjust(super.getDestroyProgress(state, player, level, pos), player, tool);
	}
}
