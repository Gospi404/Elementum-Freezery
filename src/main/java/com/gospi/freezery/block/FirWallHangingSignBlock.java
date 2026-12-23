package com.gospi.freezery.block;

import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.SoundType;

import com.gospi.freezery.init.FreezeryModWoodTypes;
import com.gospi.freezery.init.FreezeryModBlocks;

public class FirWallHangingSignBlock extends WallHangingSignBlock {
	public FirWallHangingSignBlock(BlockBehaviour.Properties properties) {
		super(FreezeryModWoodTypes.FIR_HANGING_SIGN_WOOD_TYPE, properties.sound(SoundType.HANGING_SIGN).strength(1f).noCollision().ignitedByLava().instrument(NoteBlockInstrument.BASS).forceSolidOn()
				.overrideLootTable(FreezeryModBlocks.FIR_HANGING_SIGN.get().getLootTable()).overrideDescription(FreezeryModBlocks.FIR_HANGING_SIGN.get().getDescriptionId()));
	}
}