package com.gospi.freezery.block;

import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.SoundType;

import com.gospi.freezery.init.FreezeryModWoodTypes;
import com.gospi.freezery.init.FreezeryModBlocks;

public class FirWallSignBlock extends WallSignBlock {
	public FirWallSignBlock(BlockBehaviour.Properties properties) {
		super(FreezeryModWoodTypes.FIR_SIGN_WOOD_TYPE, properties.sound(SoundType.WOOD).strength(1f).noCollision().ignitedByLava().instrument(NoteBlockInstrument.BASS).forceSolidOn().overrideLootTable(FreezeryModBlocks.FIR_SIGN.get().getLootTable())
				.overrideDescription(FreezeryModBlocks.FIR_SIGN.get().getDescriptionId()));
	}
}