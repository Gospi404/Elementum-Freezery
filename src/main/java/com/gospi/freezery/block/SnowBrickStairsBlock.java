package com.gospi.freezery.block;

import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.Blocks;

public class SnowBrickStairsBlock extends StairBlock {
	public SnowBrickStairsBlock(BlockBehaviour.Properties properties) {
		super(Blocks.AIR.defaultBlockState(), properties.mapColor(MapColor.SNOW).sound(SoundType.SNOW).strength(0.6f, 0.5f).requiresCorrectToolForDrops());
	}

	@Override
	public float getExplosionResistance() {
		return 0.5f;
	}
}