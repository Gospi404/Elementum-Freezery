package com.gospi.freezery.block;

import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.SoundType;

import com.gospi.freezery.init.FreezeryModWoodTypes;

public class FirSignBlock extends StandingSignBlock {
	public FirSignBlock(BlockBehaviour.Properties properties) {
		super(FreezeryModWoodTypes.FIR_SIGN_WOOD_TYPE, properties.sound(SoundType.WOOD).strength(1f).noCollision().ignitedByLava().instrument(NoteBlockInstrument.BASS).forceSolidOn());
	}
}