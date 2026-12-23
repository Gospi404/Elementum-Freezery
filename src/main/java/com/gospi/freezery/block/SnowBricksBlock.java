package com.gospi.freezery.block;

import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.Block;

public class SnowBricksBlock extends Block {
	public SnowBricksBlock(BlockBehaviour.Properties properties) {
		super(properties.mapColor(MapColor.SNOW).sound(SoundType.SNOW).strength(0.6f, 0.5f).requiresCorrectToolForDrops());
	}
}