package com.ceniza.world.item;

import java.util.List;
import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * Consumible médico: se aplica manteniendo clic derecho, se gasta al terminar y cuenta como
 * "objeto usado" en las estadísticas (lo usan las especialidades y la infección).
 */
public class MedicalItem extends Item {
	private final int useTicks;
	private final UseAnim anim;
	private final SoundEvent sound;
	private final Consumer<LivingEntity> effect;

	public MedicalItem(Properties properties, int useTicks, UseAnim anim, SoundEvent sound, Consumer<LivingEntity> effect) {
		super(properties);
		this.useTicks = useTicks;
		this.anim = anim;
		this.sound = sound;
		this.effect = effect;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		player.startUsingItem(hand);
		return InteractionResultHolder.consume(player.getItemInHand(hand));
	}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity entity) {
		return useTicks;
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return anim;
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		if (!level.isClientSide) {
			effect.accept(entity);
			level.playSound(null, entity.blockPosition(), sound, SoundSource.PLAYERS, 0.8F, 1.0F);
			if (entity instanceof ServerPlayer player) {
				player.awardStat(Stats.ITEM_USED.get(this));
				player.getCooldowns().addCooldown(this, 20);
			}
		}
		if (!(entity instanceof Player p) || !p.getAbilities().instabuild) {
			stack.shrink(1);
		}
		return stack;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable(getDescriptionId() + ".desc").withStyle(ChatFormatting.GRAY));
	}
}
