package com.ceniza.skill;

import com.ceniza.Ceniza;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Paquetes del árbol de especialidades. */
public final class SkillNetworking {
	private SkillNetworking() {
	}

	/** Servidor → cliente: todo el progreso del jugador, más el día de la plaga y la amenaza donde está. */
	public record SyncPayload(CompoundTag data, int day, int threat) implements CustomPacketPayload {
		public static final Type<SyncPayload> TYPE = new Type<>(Ceniza.id("skills_sync"));
		public static final StreamCodec<FriendlyByteBuf, SyncPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.COMPOUND_TAG, SyncPayload::data,
			ByteBufCodecs.VAR_INT, SyncPayload::day,
			ByteBufCodecs.VAR_INT, SyncPayload::threat,
			SyncPayload::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}

		public SkillData decode() {
			return SkillData.CODEC.parse(NbtOps.INSTANCE, data).result().orElseGet(SkillData::new);
		}

		public static CompoundTag encode(SkillData data) {
			Tag tag = SkillData.CODEC.encodeStart(NbtOps.INSTANCE, data).result().orElse(new CompoundTag());
			return tag instanceof CompoundTag c ? c : new CompoundTag();
		}
	}

	/** Servidor → cliente: has ganado experiencia (para el aviso flotante). */
	public record XpPayload(byte branch, int amount, boolean levelUp) implements CustomPacketPayload {
		public static final Type<XpPayload> TYPE = new Type<>(Ceniza.id("skills_xp"));
		public static final StreamCodec<FriendlyByteBuf, XpPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.BYTE, XpPayload::branch,
			ByteBufCodecs.VAR_INT, XpPayload::amount,
			ByteBufCodecs.BOOL, XpPayload::levelUp,
			XpPayload::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** Servidor → cliente: abre la pantalla de elegir profesión. */
	public record OpenProfessionPayload() implements CustomPacketPayload {
		public static final Type<OpenProfessionPayload> TYPE = new Type<>(Ceniza.id("skills_open_profession"));
		public static final StreamCodec<FriendlyByteBuf, OpenProfessionPayload> CODEC = StreamCodec.unit(new OpenProfessionPayload());

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** Cliente → servidor: desbloquear un nodo. */
	public record UnlockPayload(String node) implements CustomPacketPayload {
		public static final Type<UnlockPayload> TYPE = new Type<>(Ceniza.id("skills_unlock"));
		public static final StreamCodec<FriendlyByteBuf, UnlockPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8, UnlockPayload::node, UnlockPayload::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** Cliente → servidor: profesión elegida ("" = sin profesión). */
	public record ChooseProfessionPayload(String profession) implements CustomPacketPayload {
		public static final Type<ChooseProfessionPayload> TYPE = new Type<>(Ceniza.id("skills_choose_profession"));
		public static final StreamCodec<FriendlyByteBuf, ChooseProfessionPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8, ChooseProfessionPayload::profession, ChooseProfessionPayload::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	static void registerTypes() {
		PayloadTypeRegistry.playS2C().register(SyncPayload.TYPE, SyncPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(XpPayload.TYPE, XpPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(OpenProfessionPayload.TYPE, OpenProfessionPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(UnlockPayload.TYPE, UnlockPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(ChooseProfessionPayload.TYPE, ChooseProfessionPayload.CODEC);
	}
}
