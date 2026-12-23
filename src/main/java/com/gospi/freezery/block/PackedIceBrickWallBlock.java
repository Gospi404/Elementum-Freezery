package com.gospi.freezery.block;

import net.neoforged.neoforge.common.util.DeferredSoundType;

import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;

public class PackedIceBrickWallBlock extends WallBlock {
	public PackedIceBrickWallBlock(BlockBehaviour.Properties properties) {
		super(properties.mapColor(MapColor.ICE)
				.sound(new DeferredSoundType(1.0f, 1.0f, () -> BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("freezery:packed_ice_break")), () -> BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("freezery:packed_ice_step")),
						() -> BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("freezery:packed_ice_place")), () -> BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("freezery:packed_ice_hit")),
						() -> BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("freezery:packed_ice_hit"))))
				.strength(0.5f).requiresCorrectToolForDrops().friction(0.98f).instrument(NoteBlockInstrument.CHIME).forceSolidOn());
	}
}