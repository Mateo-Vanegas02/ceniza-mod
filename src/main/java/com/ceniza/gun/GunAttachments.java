package com.ceniza.gun;

import java.util.HashMap;
import java.util.Map;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** Accesorios montados en un arma: ranura ("optic", "muzzle"...) -> id del accesorio. */
public record GunAttachments(Map<String, String> bySlot) {
	public static final GunAttachments EMPTY = new GunAttachments(Map.of());

	public static final Codec<GunAttachments> CODEC = Codec.unboundedMap(Codec.STRING, Codec.STRING)
		.xmap(m -> new GunAttachments(Map.copyOf(m)), GunAttachments::bySlot);

	public static final StreamCodec<ByteBuf, GunAttachments> STREAM_CODEC =
		ByteBufCodecs.map(HashMap<String, String>::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.STRING_UTF8)
			.map(m -> new GunAttachments(Map.copyOf(m)), a -> new HashMap<>(a.bySlot()));

	public GunAttachments with(AttachmentType type) {
		Map<String, String> copy = new HashMap<>(bySlot);
		copy.put(AttachmentType.slotName(type.slot()), type.id());
		return new GunAttachments(Map.copyOf(copy));
	}

	public boolean isEmpty() {
		return bySlot.isEmpty();
	}
}
