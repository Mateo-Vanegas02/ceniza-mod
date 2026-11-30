package com.ceniza.gun;

import com.ceniza.Ceniza;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Paquetes que el cliente envía al servidor. El servidor siempre valida. */
public final class GunNetworking {
	private GunNetworking() {
	}

	/** Disparo, con la rotación de la cámara en el momento exacto del disparo. */
	public record ShootPayload(float pitch, float yaw) implements CustomPacketPayload {
		public static final Type<ShootPayload> TYPE = new Type<>(Ceniza.id("shoot"));
		public static final StreamCodec<FriendlyByteBuf, ShootPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.FLOAT, ShootPayload::pitch,
			ByteBufCodecs.FLOAT, ShootPayload::yaw,
			ShootPayload::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public record ReloadPayload() implements CustomPacketPayload {
		public static final Type<ReloadPayload> TYPE = new Type<>(Ceniza.id("reload"));
		public static final StreamCodec<FriendlyByteBuf, ReloadPayload> CODEC = StreamCodec.unit(new ReloadPayload());

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public record FireModePayload() implements CustomPacketPayload {
		public static final Type<FireModePayload> TYPE = new Type<>(Ceniza.id("fire_mode"));
		public static final StreamCodec<FriendlyByteBuf, FireModePayload> CODEC = StreamCodec.unit(new FireModePayload());

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** Mantenimiento del arma en la mano (tecla V). */
	public record MaintainPayload() implements CustomPacketPayload {
		public static final Type<MaintainPayload> TYPE = new Type<>(Ceniza.id("maintain"));
		public static final StreamCodec<FriendlyByteBuf, MaintainPayload> CODEC = StreamCodec.unit(new MaintainPayload());

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** Enciende o apaga el puntero láser del arma en la mano (tecla L). */
	public record LaserTogglePayload() implements CustomPacketPayload {
		public static final Type<LaserTogglePayload> TYPE = new Type<>(Ceniza.id("laser_toggle"));
		public static final StreamCodec<FriendlyByteBuf, LaserTogglePayload> CODEC = StreamCodec.unit(new LaserTogglePayload());

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** Servidor → cliente: el disparo ha acertado (0 cuerpo, 1 cabeza, 2 muerto). */
	public record HitPayload(byte kind) implements CustomPacketPayload {
		public static final Type<HitPayload> TYPE = new Type<>(Ceniza.id("hit"));
		public static final StreamCodec<FriendlyByteBuf, HitPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.BYTE, HitPayload::kind, HitPayload::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public static void registerCommon() {
		PayloadTypeRegistry.playC2S().register(MaintainPayload.TYPE, MaintainPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(LaserTogglePayload.TYPE, LaserTogglePayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(LaserTogglePayload.TYPE, (payload, context) ->
			GunLogic.toggleLaser(context.player()));
		PayloadTypeRegistry.playS2C().register(HitPayload.TYPE, HitPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(MaintainPayload.TYPE, (payload, context) ->
			GunLogic.startMaintain(context.player()));
		PayloadTypeRegistry.playC2S().register(ShootPayload.TYPE, ShootPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(ReloadPayload.TYPE, ReloadPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(FireModePayload.TYPE, FireModePayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(ShootPayload.TYPE, (payload, context) ->
			GunLogic.shoot(context.player(), payload.pitch(), payload.yaw()));
		ServerPlayNetworking.registerGlobalReceiver(ReloadPayload.TYPE, (payload, context) ->
			GunLogic.startReload(context.player()));
		ServerPlayNetworking.registerGlobalReceiver(FireModePayload.TYPE, (payload, context) ->
			GunLogic.toggleFireMode(context.player()));
	}
}
