package com.ceniza.entity;

import com.ceniza.Ceniza;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;

/** Efectos propios de los zombis. */
public final class ModEffects {
	public static final Holder<MobEffect> BLEEDING =
		Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Ceniza.id("bleeding"), new BleedingEffect());

	private ModEffects() {
	}

	public static void init() {
	}
}
