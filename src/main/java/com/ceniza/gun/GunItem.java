package com.ceniza.gun;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Arma de fuego genérica. Clic izquierdo dispara (lo gestiona el cliente y lo valida el servidor),
 * clic derecho mantenido apunta.
 */
public class GunItem extends Item {
	private final GunType type;

	public GunItem(GunType type, Properties properties) {
		super(properties.stacksTo(1));
		this.type = type;
	}

	public GunType type() {
		return type;
	}

	public static int loadedAmmo(ItemStack stack) {
		return stack.getOrDefault(ModComponents.LOADED_AMMO, 0);
	}

	public int fireMode(ItemStack stack) {
		int mode = stack.getOrDefault(ModComponents.FIRE_MODE, type.defaultMode());
		return type.hasMode(mode) ? mode : type.defaultMode();
	}

	public static String modeName(GunType type, int mode) {
		if (mode == GunType.AUTO) return "AUTO";
		if (mode == GunType.BURST) return "RÁFAGA";
		return switch (type.action()) {
			case PUMP -> "BOMBEO";
			case LEVER -> "PALANCA";
			case BOLT -> "CERROJO";
			case BREAK -> "BASCULANTE";
			case SINGLE -> "TIRO ÚNICO";
			case REVOLVER -> "DOBLE ACCIÓN";
			default -> "SEMI";
		};
	}

	/** Estado del arma entre 0 y 1. */
	public static float condition(ItemStack stack) {
		return stack.getOrDefault(ModComponents.CONDITION, 10000) / 10000.0F;
	}

	public static void setCondition(ItemStack stack, float value) {
		int v = Math.round(Mth.clamp(value, 0.0F, 1.0F) * 10000.0F);
		if (v >= 10000) stack.remove(ModComponents.CONDITION);
		else stack.set(ModComponents.CONDITION, v);
	}

	/** Desgasta el arma por los disparos hechos. */
	public static void wear(ItemStack stack, GunType type, int shots) {
		wear(stack, type, shots, 1.0F);
	}

	/** Desgaste con multiplicador del jugador (PlayerGunModifiers.wear). */
	public static void wear(ItemStack stack, GunType type, int shots, float mult) {
		int c = stack.getOrDefault(ModComponents.CONDITION, 10000);
		float raw = 10000.0F * shots * Math.max(0.0F, mult) / Math.max(1, type.lifeShots());
		int loss = mult <= 0.0F ? 0 : Math.max(1, Math.round(raw));
		stack.set(ModComponents.CONDITION, Math.max(0, c - loss));
	}

	public static boolean jammed(ItemStack stack) {
		return stack.getOrDefault(ModComponents.JAMMED, false);
	}

	public static boolean cocked(ItemStack stack) {
		return stack.getOrDefault(ModComponents.COCKED, false);
	}

	/** Ballesta tensándose (aún no armada). */
	public static boolean cranking(LivingEntity entity, ItemStack stack) {
		return stack.getItem() instanceof GunItem g && g.type.isDrawn() && g.type.projectile() != GunType.Projectile.ARROW
			&& !cocked(stack) && entity.isUsingItem() && entity.getUseItem() == stack;
	}

	/** Ticks que lleva tensando (arco o ballesta). */
	public static int drawTime(LivingEntity entity, ItemStack stack) {
		if (!entity.isUsingItem() || entity.getUseItem() != stack) return 0;
		return entity.getTicksUsingItem();
	}

	/** Arma llena, para el inventario creativo. */
	public ItemStack loadedStack() {
		ItemStack stack = new ItemStack(this);
		stack.set(ModComponents.LOADED_AMMO, type.magazine());
		return stack;
	}

	// Clic derecho mantenido: apuntar; con arco, tensar; con ballesta sin armar, tensarla.
	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (hand != InteractionHand.MAIN_HAND) {
			return InteractionResultHolder.pass(stack);
		}
		if (type.isDrawn()) {
			if (type.projectile() == GunType.Projectile.ARROW) {
				if (!player.getAbilities().instabuild && !player.getInventory().hasAnyMatching(s -> s.is(type.ammo()))) {
					if (!level.isClientSide) player.displayClientMessage(Component.literal("No tienes flechas"), true);
					return InteractionResultHolder.fail(stack);
				}
				level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.BOW_DRAW, net.minecraft.sounds.SoundSource.PLAYERS, 0.7F, 1.0F);
			} else if (!cocked(stack)) {
				if (loadedAmmo(stack) <= 0) {
					if (!level.isClientSide) player.displayClientMessage(Component.literal("Sin virotes · pulsa R para recargar"), true);
					return InteractionResultHolder.fail(stack);
				}
				level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.CROSSBOW_LOAD_START, net.minecraft.sounds.SoundSource.PLAYERS, 0.8F, 1.0F);
			}
		}
		player.startUsingItem(hand);
		return InteractionResultHolder.consume(stack);
	}

	@Override
	public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
		if (level.isClientSide || !type.isDrawn() || type.projectile() == GunType.Projectile.ARROW || cocked(stack)) {
			return;
		}
		if (getUseDuration(stack, entity) - remaining >= type.drawTicks()) {
			stack.set(ModComponents.COCKED, true);
			level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), ModSounds.CROSSBOW_LOAD_END, net.minecraft.sounds.SoundSource.PLAYERS, 0.9F, 1.0F);
		}
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
		if (level.isClientSide || !(entity instanceof net.minecraft.server.level.ServerPlayer player)) {
			return;
		}
		if (type.isDrawn() && type.projectile() == GunType.Projectile.ARROW) {
			float power = Math.min(1.0F, (getUseDuration(stack, entity) - timeLeft) / (float) type.drawTicks());
			if (power >= 0.2F) {
				GunLogic.fireBow(player, stack, power);
			}
		}
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.NONE;
	}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity entity) {
		return 72000;
	}

	@Override
	public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
		return false;
	}

	// Que el arma no "baje y suba" en la mano cada vez que cambia la munición.
	@Override
	public boolean allowComponentsUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
		return false;
	}

	@Override
	public boolean isBarVisible(ItemStack stack) {
		return !(type.isDrawn() && type.projectile() == GunType.Projectile.ARROW) || condition(stack) < 1.0F;
	}

	@Override
	public int getBarWidth(ItemStack stack) {
		if (type.isDrawn() && type.projectile() == GunType.Projectile.ARROW) {
			return Math.round(13.0F * condition(stack));
		}
		return Math.min(13, Math.round(13.0F * loadedAmmo(stack) / GunStats.of(stack).magazine));
	}

	@Override
	public int getBarColor(ItemStack stack) {
		if (jammed(stack)) return 0xE05555;
		if (type.isDrawn() && type.projectile() == GunType.Projectile.ARROW) {
			return Mth.hsvToRgb(Math.max(0.0F, condition(stack) / 3.0F), 1.0F, 1.0F);
		}
		return loadedAmmo(stack) == 0 ? 0xB33A3A : 0xD9A441;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		GunStats s = GunStats.of(stack);
		int pct = Math.round(s.condition * 100);
		ChatFormatting cc = s.condition >= 0.75F ? ChatFormatting.GREEN : s.condition >= 0.5F ? ChatFormatting.YELLOW : ChatFormatting.RED;
		tooltip.add(Component.literal("Estado: " + pct + " %").withStyle(cc));
		if (jammed(stack)) {
			tooltip.add(Component.literal("¡Encasquillada! Pulsa R para despejarla").withStyle(ChatFormatting.RED));
		}
		if (s.condition < 0.5F) {
			tooltip.add(Component.literal("Desgastada: pierde daño y precisión y puede encasquillarse").withStyle(ChatFormatting.RED));
		}
		if (type.isDrawn() && type.projectile() == GunType.Projectile.ARROW) {
			tooltip.add(Component.literal("Usa flechas del inventario").withStyle(ChatFormatting.GRAY));
			tooltip.add(Component.literal("Mantén clic der. para tensar y suelta para disparar").withStyle(ChatFormatting.DARK_GRAY));
			tooltip.add(Component.literal("V (mantener): mantenimiento con kit").withStyle(ChatFormatting.DARK_GRAY));
			return;
		}
		String unit = type.projectile() == GunType.Projectile.FLAME ? "Depósito: " : "Cargador: ";
		tooltip.add(Component.literal(unit + loadedAmmo(stack) + " / " + s.magazine).withStyle(ChatFormatting.GOLD));
		tooltip.add(Component.translatable(type.ammo().getDescriptionId()).withStyle(ChatFormatting.GRAY));
		String dmg = type.pellets() > 1 ? type.pellets() + " × " + fmt(s.damage) : fmt(s.damage);
		tooltip.add(Component.literal("Daño " + dmg + " · " + type.rpm() + " disp/min · " + (int) s.range + " bloques").withStyle(ChatFormatting.DARK_GRAY));
		StringBuilder modes = new StringBuilder();
		for (int m : new int[] {GunType.SEMI, GunType.BURST, GunType.AUTO}) {
			if (type.hasMode(m)) {
				if (modes.length() > 0) modes.append(" / ");
				modes.append(modeName(type, m));
			}
		}
		tooltip.add(Component.literal("Modo: " + modeName(type, fireMode(stack)) + (Integer.bitCount(type.modes()) > 1 ? " (B cambia: " + modes + ")" : "")).withStyle(ChatFormatting.DARK_GRAY));
		if (type.heavy()) {
			tooltip.add(Component.literal(type.needsBrace() ? "Muy pesada: agáchate para disparar con control" : "Pesada: te mueves más lento").withStyle(ChatFormatting.RED));
		}
		if (type.spinUpTicks() > 0) {
			tooltip.add(Component.literal("Los cañones tardan en girar antes de disparar").withStyle(ChatFormatting.RED));
		}
		for (AttachmentType a : s.attachments) {
			tooltip.add(Component.literal("+ ").withStyle(ChatFormatting.GREEN)
				.append(Component.translatable("item.ceniza." + a.id()).withStyle(ChatFormatting.GREEN)));
		}
		if (type.slots() != 0 && s.attachments.isEmpty()) {
			tooltip.add(Component.literal("Admite accesorios (banco de armero)").withStyle(ChatFormatting.DARK_GRAY));
		}
		if (s.scopeMagnification > 0) {
			tooltip.add(Component.literal("Mira " + s.scopeMagnification + "x · puesta a cero a " + type.zeroDistance() + " bloques").withStyle(ChatFormatting.AQUA));
		}
		if (s.optic != null) {
			tooltip.add(Component.literal(switch (s.optic) {
				case "nv" -> "N retícula · Mayús+N fósforo verde/blanco";
				case "thermal" -> "N retícula · Mayús+N paleta térmica";
				default -> "N cambia la retícula · Mayús+N su color";
			}).withStyle(ChatFormatting.DARK_AQUA));
		}
		if (s.laser > 0) {
			tooltip.add(Component.literal("K enciende/apaga el láser (" + (s.laserOn ? "encendido" : "apagado") + ")").withStyle(ChatFormatting.DARK_AQUA));
		}
		if (type.isDrawn()) {
			tooltip.add(Component.literal(cocked(stack) ? "Armada: clic izq. dispara" : "Mantén clic der. para tensarla").withStyle(ChatFormatting.YELLOW));
			tooltip.add(Component.literal("Clic izq. disparar · R recargar · V mantenimiento").withStyle(ChatFormatting.DARK_GRAY));
		} else {
			tooltip.add(Component.literal("Clic izq. disparar · clic der. apuntar · R recargar · V mantenimiento").withStyle(ChatFormatting.DARK_GRAY));
		}
	}

	public static String fmt(float value) {
		float r = Math.round(value * 10.0F) / 10.0F;
		return r == (int) r ? Integer.toString((int) r) : Float.toString(r).replace('.', ',');
	}
}
