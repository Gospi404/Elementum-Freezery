/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package com.gospi.freezery.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredHolder;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.*;

import java.util.function.Function;

import com.gospi.freezery.item.IceBallItem;
import com.gospi.freezery.FreezeryMod;

public class FreezeryModItems {
	public static final DeferredRegister.Items REGISTRY = DeferredRegister.createItems(FreezeryMod.MODID);
	public static final DeferredItem<Item> ICE_BALL;
	public static final DeferredItem<Item> FREEZE_SPAWN_EGG;
	public static final DeferredItem<Item> SNOW_BRICKS;
	public static final DeferredItem<Item> SNOW_BRICK_SLAB;
	public static final DeferredItem<Item> SNOW_BRICK_STAIRS;
	public static final DeferredItem<Item> SNOW_BRICK_WALL;
	public static final DeferredItem<Item> PACKED_ICE_BRICKS;
	public static final DeferredItem<Item> PACKED_ICE_BRICK_STAIRS;
	public static final DeferredItem<Item> PACKED_ICE_BRICK_SLAB;
	public static final DeferredItem<Item> PACKED_ICE_BRICK_WALL;
	public static final DeferredItem<Item> CHISELED_PACKED_ICE;
	public static final DeferredItem<Item> FIR_LOG;
	public static final DeferredItem<Item> FIR_WOOD;
	public static final DeferredItem<Item> STRIPPED_FIR_LOG;
	public static final DeferredItem<Item> STRIPPED_FIR_WOOD;
	public static final DeferredItem<Item> FIR_PLANKS;
	public static final DeferredItem<Item> FIR_LEAVES;
	public static final DeferredItem<Item> FIR_STAIRS;
	public static final DeferredItem<Item> FIR_SLAB;
	public static final DeferredItem<Item> FIR_FENCE;
	public static final DeferredItem<Item> FIR_FENCE_GATE;
	public static final DeferredItem<Item> FIR_DOOR;
	public static final DeferredItem<Item> FIR_TRAPDOOR;
	public static final DeferredItem<Item> FIR_PRESSURE_PLATE;
	public static final DeferredItem<Item> FIR_BUTTON;
	public static final DeferredItem<Item> FIR_SIGN;
	public static final DeferredItem<Item> FIR_HANGING_SIGN;
	public static final DeferredItem<Item> FIR_BOAT;
	public static final DeferredItem<Item> FIR_CHEST_BOAT;
	public static final DeferredItem<Item> FIR_SAPLING;
	public static final DeferredItem<Item> PENGUIN_SPAWN_EGG;
	public static final DeferredItem<Item> ICEOLOGER_SPAWN_EGG;
	public static final DeferredItem<Item> OWL_SPAWN_EGG;
	static {
		ICE_BALL = register("ice_ball", IceBallItem::new);
		FREEZE_SPAWN_EGG = register("freeze_spawn_egg", properties -> new SpawnEggItem(properties.spawnEgg(FreezeryModEntities.FREEZE.get())));
		SNOW_BRICKS = block(FreezeryModBlocks.SNOW_BRICKS);
		SNOW_BRICK_SLAB = block(FreezeryModBlocks.SNOW_BRICK_SLAB);
		SNOW_BRICK_STAIRS = block(FreezeryModBlocks.SNOW_BRICK_STAIRS);
		SNOW_BRICK_WALL = block(FreezeryModBlocks.SNOW_BRICK_WALL);
		PACKED_ICE_BRICKS = block(FreezeryModBlocks.PACKED_ICE_BRICKS);
		PACKED_ICE_BRICK_STAIRS = block(FreezeryModBlocks.PACKED_ICE_BRICK_STAIRS);
		PACKED_ICE_BRICK_SLAB = block(FreezeryModBlocks.PACKED_ICE_BRICK_SLAB);
		PACKED_ICE_BRICK_WALL = block(FreezeryModBlocks.PACKED_ICE_BRICK_WALL);
		CHISELED_PACKED_ICE = block(FreezeryModBlocks.CHISELED_PACKED_ICE);
		FIR_LOG = block(FreezeryModBlocks.FIR_LOG);
		FIR_WOOD = block(FreezeryModBlocks.FIR_WOOD);
		STRIPPED_FIR_LOG = block(FreezeryModBlocks.STRIPPED_FIR_LOG);
		STRIPPED_FIR_WOOD = block(FreezeryModBlocks.STRIPPED_FIR_WOOD);
		FIR_PLANKS = block(FreezeryModBlocks.FIR_PLANKS);
		FIR_LEAVES = block(FreezeryModBlocks.FIR_LEAVES);
		FIR_STAIRS = block(FreezeryModBlocks.FIR_STAIRS);
		FIR_SLAB = block(FreezeryModBlocks.FIR_SLAB);
		FIR_FENCE = block(FreezeryModBlocks.FIR_FENCE);
		FIR_FENCE_GATE = block(FreezeryModBlocks.FIR_FENCE_GATE);
		FIR_DOOR = doubleBlock(FreezeryModBlocks.FIR_DOOR);
		FIR_TRAPDOOR = block(FreezeryModBlocks.FIR_TRAPDOOR);
		FIR_PRESSURE_PLATE = block(FreezeryModBlocks.FIR_PRESSURE_PLATE);
		FIR_BUTTON = block(FreezeryModBlocks.FIR_BUTTON);
		FIR_SIGN = signBlock(FreezeryModBlocks.FIR_SIGN, FreezeryModBlocks.FIR_WALL_SIGN, new Item.Properties().stacksTo(16));
		FIR_HANGING_SIGN = hangingSignBlock(FreezeryModBlocks.FIR_HANGING_SIGN, FreezeryModBlocks.FIR_WALL_HANGING_SIGN, new Item.Properties().stacksTo(16));
		FIR_BOAT = register("fir_boat", properties -> new BoatItem(FreezeryModEntities.FIR_BOAT.get(), properties.stacksTo(1)));
		FIR_CHEST_BOAT = register("fir_chest_boat", properties -> new BoatItem(FreezeryModEntities.FIR_CHEST_BOAT.get(), properties.stacksTo(1)));
		FIR_SAPLING = block(FreezeryModBlocks.FIR_SAPLING);
		PENGUIN_SPAWN_EGG = register("penguin_spawn_egg", properties -> new SpawnEggItem(properties.spawnEgg(FreezeryModEntities.PENGUIN.get())));
		ICEOLOGER_SPAWN_EGG = register("iceologer_spawn_egg", properties -> new SpawnEggItem(properties.spawnEgg(FreezeryModEntities.ICEOLOGER.get())));
		OWL_SPAWN_EGG = register("owl_spawn_egg", properties -> new SpawnEggItem(properties.spawnEgg(FreezeryModEntities.OWL.get())));
	}

	// Start of user code block custom items
	// End of user code block custom items
	private static <I extends Item> DeferredItem<I> register(String name, Function<Item.Properties, ? extends I> supplier) {
		return REGISTRY.registerItem(name, supplier, Item.Properties::new);
	}

	private static DeferredItem<Item> block(DeferredHolder<Block, Block> block) {
		return block(block, new Item.Properties());
	}

	private static DeferredItem<Item> block(DeferredHolder<Block, Block> block, Item.Properties properties) {
		return REGISTRY.registerItem(block.getId().getPath(), prop -> new BlockItem(block.get(), prop), () -> properties);
	}

	private static DeferredItem<Item> doubleBlock(DeferredHolder<Block, Block> block) {
		return doubleBlock(block, new Item.Properties());
	}

	private static DeferredItem<Item> doubleBlock(DeferredHolder<Block, Block> block, Item.Properties properties) {
		return REGISTRY.registerItem(block.getId().getPath(), prop -> new DoubleHighBlockItem(block.get(), prop), () -> properties);
	}

	private static DeferredItem<Item> signBlock(DeferredHolder<Block, Block> block, DeferredHolder<Block, Block> wallBlock) {
		return signBlock(block, wallBlock, new Item.Properties());
	}

	private static DeferredItem<Item> signBlock(DeferredHolder<Block, Block> block, DeferredHolder<Block, Block> wallBlock, Item.Properties properties) {
		return REGISTRY.registerItem(block.getId().getPath(), prop -> new SignItem(block.get(), wallBlock.get(), prop), () -> properties);
	}

	private static DeferredItem<Item> hangingSignBlock(DeferredHolder<Block, Block> block, DeferredHolder<Block, Block> wallBlock) {
		return hangingSignBlock(block, wallBlock, new Item.Properties());
	}

	private static DeferredItem<Item> hangingSignBlock(DeferredHolder<Block, Block> block, DeferredHolder<Block, Block> wallBlock, Item.Properties properties) {
		return REGISTRY.registerItem(block.getId().getPath(), prop -> new HangingSignItem(block.get(), wallBlock.get(), prop), () -> properties);
	}
}