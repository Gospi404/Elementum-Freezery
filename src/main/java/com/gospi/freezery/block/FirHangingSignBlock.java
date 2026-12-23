package com.gospi.freezery.block;

import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.CeilingHangingSignBlock;

import com.gospi.freezery.init.FreezeryModWoodTypes;

public class FirHangingSignBlock extends CeilingHangingSignBlock {
	public FirHangingSignBlock(BlockBehaviour.Properties properties) {
		super(FreezeryModWoodTypes.FIR_HANGING_SIGN_WOOD_TYPE, properties.sound(SoundType.HANGING_SIGN).strength(1f).noCollision().ignitedByLava().instrument(NoteBlockInstrument.BASS).forceSolidOn());
	}
}