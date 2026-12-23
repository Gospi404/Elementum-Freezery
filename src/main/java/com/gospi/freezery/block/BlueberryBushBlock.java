package com.gospi.freezery.block;

import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionResult;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.BlockPos;

import com.gospi.freezery.FreezeryContent;

/**
 * Куст голубики: копия сладкой ягоды (4 стадии роста, колется, ягоды собираются ПКМ),
 * но отдаёт freezery:blueberry вместо sweet_berries.
 */
public class BlueberryBushBlock extends SweetBerryBushBlock {
	public BlueberryBushBlock(BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		int age = state.getValue(AGE);
		if (age > 1) {
			int count = 1 + level.getRandom().nextInt(2) + (age == 3 ? 1 : 0);
			popResource(level, pos, new ItemStack(FreezeryContent.BLUEBERRY.get(), count));
			level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 0.8F + level.getRandom().nextFloat() * 0.4F);
			BlockState picked = state.setValue(AGE, 1);
			level.setBlock(pos, picked, 2);
			level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, picked));
			return InteractionResult.SUCCESS;
		}
		return super.useWithoutItem(state, level, pos, player, hitResult);
	}

	// "Взять блок" (колёсико): даёт голубику. Без @Override — сигнатура менялась между версиями.
	public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
		return new ItemStack(FreezeryContent.BLUEBERRY.get());
	}
}