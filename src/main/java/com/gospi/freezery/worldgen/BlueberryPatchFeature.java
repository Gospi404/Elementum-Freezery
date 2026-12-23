package com.gospi.freezery.worldgen;

import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;

import com.gospi.freezery.FreezeryContent;

/**
 * Заросли голубики: несколько попыток поставить спелый куст рядом с точкой origin
 * (замена random_patch, которого нет в этой версии).
 */
public class BlueberryPatchFeature extends Feature<NoneFeatureConfiguration> {
	private static final int TRIES = 64;
	private static final int SPREAD_XZ = 6;
	private static final int SPREAD_Y = 3;

	public BlueberryPatchFeature() {
		super(NoneFeatureConfiguration.CODEC);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		WorldGenLevel level = context.level();
		RandomSource random = context.random();
		BlockPos origin = context.origin();

		BlockState bush = FreezeryContent.BLUEBERRY_BUSH.get().defaultBlockState().setValue(SweetBerryBushBlock.AGE, 3);
		int placed = 0;
		for (int i = 0; i < TRIES; i++) {
			BlockPos pos = origin.offset(
					random.nextInt(SPREAD_XZ + 1) - random.nextInt(SPREAD_XZ + 1),
					random.nextInt(SPREAD_Y + 1) - random.nextInt(SPREAD_Y + 1),
					random.nextInt(SPREAD_XZ + 1) - random.nextInt(SPREAD_XZ + 1));
			if (level.getBlockState(pos).isAir() && bush.canSurvive(level, pos)) {
				level.setBlock(pos, bush, 2);
				placed++;
			}
		}
		return placed > 0;
	}
}