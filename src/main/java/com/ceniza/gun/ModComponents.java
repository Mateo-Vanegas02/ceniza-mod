package com.ceniza.gun;

import com.ceniza.Ceniza;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;

public final class ModComponents {
	/** Balas que quedan en el cargador del arma. */
	public static final DataComponentType<Integer> LOADED_AMMO = Registry.register(
		BuiltInRegistries.DATA_COMPONENT_TYPE, Ceniza.id("loaded_ammo"),
		DataComponentType.<Integer>builder().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());

	/** Modo de fuego elegido: GunType.SEMI, AUTO o BURST. */
	public static final DataComponentType<Integer> FIRE_MODE = Registry.register(
		BuiltInRegistries.DATA_COMPONENT_TYPE, Ceniza.id("fire_mode"),
		DataComponentType.<Integer>builder().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());

	/** Accesorios montados. */
	public static final DataComponentType<GunAttachments> ATTACHMENTS = Registry.register(
		BuiltInRegistries.DATA_COMPONENT_TYPE, Ceniza.id("attachments"),
		DataComponentType.<GunAttachments>builder().persistent(GunAttachments.CODEC).networkSynchronized(GunAttachments.STREAM_CODEC).build());

	/** Estado del arma de 0 a 10000 (100,00 %). Sin componente = nueva. */
	public static final DataComponentType<Integer> CONDITION = Registry.register(
		BuiltInRegistries.DATA_COMPONENT_TYPE, Ceniza.id("condition"),
		DataComponentType.<Integer>builder().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());

	/** El arma se ha encasquillado: hay que pulsar R para despejarla. */
	public static final DataComponentType<Boolean> JAMMED = Registry.register(
		BuiltInRegistries.DATA_COMPONENT_TYPE, Ceniza.id("jammed"),
		DataComponentType.<Boolean>builder().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build());

	/** Ballesta tensada y lista para disparar. */
	public static final DataComponentType<Boolean> COCKED = Registry.register(
		BuiltInRegistries.DATA_COMPONENT_TYPE, Ceniza.id("cocked"),
		DataComponentType.<Boolean>builder().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build());

	/** Puntero láser encendido (sin componente = encendido). */
	public static final DataComponentType<Boolean> LASER_ON = Registry.register(
		BuiltInRegistries.DATA_COMPONENT_TYPE, Ceniza.id("laser_on"),
		DataComponentType.<Boolean>builder().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build());

	private ModComponents() {
	}

	public static void register() {
	}
}
