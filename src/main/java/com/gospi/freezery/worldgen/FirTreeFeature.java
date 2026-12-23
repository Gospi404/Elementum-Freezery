package com.gospi.freezery.worldgen;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.BlockPos;

/**
 * Пихта: высокий узкий конус из ярусов лапника.
 *  - обычная: ствол 1x1, высота 10-15, радиус кроны до 3;
 *  - мега:    ствол 2x2 (сужается до 1x1 у верхушки), высота 24-32, радиус кроны до 5.
 *
 * Ярус = широкий нижний слой, над ним слои уже. Радиус ярусов уменьшается к вершине,
 * на верхушке остаётся тонкий шпиль.
 * Для мега-дерева точка origin — северо-западный угол стволовой 2x2 (так её отдаёт саженец 2x2).
 */
public class FirTreeFeature extends Feature<NoneFeatureConfiguration> {
	/** id блоков из твоего мода (namespace freezery). Если у тебя называются иначе — поменяй здесь. */
	public static final String LOG_ID = "fir_log";
	public static final String LEAVES_ID = "fir_leaves";

	private static final Logger LOGGER = LogUtils.getLogger();

	private final boolean mega;

	public FirTreeFeature(boolean mega) {
		super(NoneFeatureConfiguration.CODEC);
		this.mega = mega;
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		WorldGenLevel level = context.level();
		RandomSource random = context.random();
		BlockPos origin = context.origin();

		BlockState log = blockOrDefault(LOG_ID, Blocks.SPRUCE_LOG).defaultBlockState();
		BlockState leaves = blockOrDefault(LEAVES_ID, Blocks.SPRUCE_LEAVES).defaultBlockState();

		final int size = mega ? 2 : 1;
		final int height = mega ? 24 + random.nextInt(9) : 10 + random.nextInt(6);
		final int bare = mega ? 5 : 2;          // сколько блоков снизу ствол без листвы
		final int maxRadius = mega ? 5 : 3;
		final int period = mega ? 3 : 2;        // высота яруса
		final int spire = mega ? 3 : 2;         // слоёв листвы выше ствола

		// 1. Опора под всем стволом: любой непустой блок без жидкости (саженец уже стоял на подходящей почве)
		for (int tx = 0; tx < size; tx++) {
			for (int tz = 0; tz < size; tz++) {
				BlockPos groundPos = origin.offset(tx, -1, tz);
				BlockState ground = level.getBlockState(groundPos);
				if (ground.isAir() || !ground.getFluidState().isEmpty()) {
					LOGGER.warn("[freezery] {} fir: no ground under trunk at {} ({})", mega ? "mega" : "regular", groundPos, ground);
					return false;
				}
			}
		}
		// 2. Место под ствол
		for (int tx = 0; tx < size; tx++) {
			for (int tz = 0; tz < size; tz++) {
				for (int y = 0; y < trunkTop(tx, tz, height); y++) {
					BlockPos trunkPos = origin.offset(tx, y, tz);
					if (!canReplace(level, trunkPos)) {
						LOGGER.warn("[freezery] {} fir: trunk blocked at {} by {}", mega ? "mega" : "regular", trunkPos, level.getBlockState(trunkPos));
						return false;
					}
				}
			}
		}

		// 3. Ствол (+ земля под ним становится обычной землёй, как у ванильных деревьев)
		for (int tx = 0; tx < size; tx++) {
			for (int tz = 0; tz < size; tz++) {
				BlockPos below = origin.offset(tx, -1, tz);
				BlockState groundState = level.getBlockState(below);
				if (groundState.is(Blocks.GRASS_BLOCK) || groundState.is(Blocks.PODZOL) || groundState.is(Blocks.MYCELIUM))
					level.setBlock(below, Blocks.DIRT.defaultBlockState(), 19);
				for (int y = 0; y < trunkTop(tx, tz, height); y++) {
					level.setBlock(origin.offset(tx, y, tz), log, 19);
				}
			}
		}

		// 4. Ярусы листвы
		for (int y = bare; y < height + spire; y++) {
			int radius;
			if (y >= height) {
				radius = 0; // шпиль
			} else {
				int i = y - bare;
				float t = i / (float) Math.max(1, height - 1 - bare);
				int baseR = Math.max(1, Math.round(maxRadius * (1.0F - t)));
				int k = i % period;
				radius = k == 0 ? baseR : Math.max(baseR - k, 1);
			}
			placeLayer(level, random, origin, y, radius, size, height, leaves);
		}
		return true;
	}

	private void placeLayer(WorldGenLevel level, RandomSource random, BlockPos origin, int y, int radius, int size, int height, BlockState leaves) {
		double off = mega ? 0.5 : 0.0;
		double rr = radius + off;
		double limit = rr * rr + (mega ? 0.5 : 1.0);
		double inner = Math.max(rr - 1.0, 0.0);
		int min = -radius;
		int max = radius + (mega ? 1 : 0);

		for (int dx = min; dx <= max; dx++) {
			for (int dz = min; dz <= max; dz++) {
				double fx = dx - off;
				double fz = dz - off;
				double d2 = fx * fx + fz * fz;
				if (d2 > limit)
					continue;
				if (isTrunk(dx, dz, y, size, height))
					continue;
				// неровный край кроны
				if (radius >= 2 && d2 > inner * inner && random.nextInt(6) == 0)
					continue;
				if (!mega && radius == 1 && Math.abs(dx) == 1 && Math.abs(dz) == 1 && random.nextBoolean())
					continue;

				int distance = leafDistance(dx, y, dz, size, height);
				if (distance >= 7)
					continue; // такой лист сразу бы опал

				BlockPos pos = origin.offset(dx, y, dz);
				if (!canReplace(level, pos))
					continue;

				BlockState state = leaves;
				if (state.hasProperty(LeavesBlock.DISTANCE))
					state = state.setValue(LeavesBlock.DISTANCE, distance);
				if (state.hasProperty(LeavesBlock.PERSISTENT))
					state = state.setValue(LeavesBlock.PERSISTENT, false);
				level.setBlock(pos, state, 19);
			}
		}
	}

	/** Высота (не включительно), до которой в колонке (tx, tz) стоит бревно. Мега-ствол сужается к вершине. */
	private int trunkTop(int tx, int tz, int height) {
		return (mega && (tx != 0 || tz != 0)) ? height - 5 : height;
	}

	private boolean isTrunk(int dx, int dz, int y, int size, int height) {
		return dx >= 0 && dx < size && dz >= 0 && dz < size && y < trunkTop(dx, dz, height);
	}

	/** Расстояние листа до ближайшего бревна (как считает LeavesBlock): 1..7. */
	private int leafDistance(int x, int y, int z, int size, int height) {
		int best = 7;
		for (int tx = 0; tx < size; tx++) {
			for (int tz = 0; tz < size; tz++) {
				int top = trunkTop(tx, tz, height);
				int d = Math.abs(x - tx) + Math.abs(z - tz) + Math.max(0, y - (top - 1));
				best = Math.min(best, d);
			}
		}
		return Math.max(1, best);
	}

	private static boolean canReplace(WorldGenLevel level, BlockPos pos) {
		return level.isStateAtPosition(pos, s -> s.isAir() || s.is(BlockTags.LEAVES) || s.is(BlockTags.REPLACEABLE_BY_TREES) || s.is(Blocks.SNOW));
	}

	private static Block blockOrDefault(String id, Block fallback) {
		Block block = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("freezery", id));
		return block == Blocks.AIR ? fallback : block;
	}
}