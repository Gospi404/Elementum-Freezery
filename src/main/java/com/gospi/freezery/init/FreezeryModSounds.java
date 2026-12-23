/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package com.gospi.freezery.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;

import com.gospi.freezery.FreezeryMod;

public class FreezeryModSounds {
	public static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create(Registries.SOUND_EVENT, FreezeryMod.MODID);
	public static final DeferredHolder<SoundEvent, SoundEvent> PACKED_ICE_PLACE = REGISTRY.register("packed_ice_place", () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("freezery", "packed_ice_place")));
	public static final DeferredHolder<SoundEvent, SoundEvent> PACKED_ICE_HIT = REGISTRY.register("packed_ice_hit", () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("freezery", "packed_ice_hit")));
	public static final DeferredHolder<SoundEvent, SoundEvent> PACKED_ICE_STEP = REGISTRY.register("packed_ice_step", () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("freezery", "packed_ice_step")));
	public static final DeferredHolder<SoundEvent, SoundEvent> ICEOLOGER_HURT = REGISTRY.register("iceologer_hurt", () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("freezery", "iceologer_hurt")));
	public static final DeferredHolder<SoundEvent, SoundEvent> ICEOLOGER_DEATH = REGISTRY.register("iceologer_death", () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("freezery", "iceologer_death")));
	public static final DeferredHolder<SoundEvent, SoundEvent> ICEOLOGER_AMBIENT = REGISTRY.register("iceologer_ambient", () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("freezery", "iceologer_ambient")));
	public static final DeferredHolder<SoundEvent, SoundEvent> PACKED_ICE_BREAK = REGISTRY.register("packed_ice_break", () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("freezery", "packed_ice_break")));
}