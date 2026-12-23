/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package com.gospi.freezery.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.client.renderer.Sheets;

import java.util.function.Function;

import com.gospi.freezery.block.*;
import com.gospi.freezery.FreezeryMod;

@EventBusSubscriber
public class FreezeryModBlocks {
	public static final DeferredRegister.Blocks REGISTRY = DeferredRegister.createBlocks(FreezeryMod.MODID);
	public static final DeferredBlock<Block> SNOW_BRICKS;
	public static final DeferredBlock<Block> SNOW_BRICK_SLAB;
	public static final DeferredBlock<Block> SNOW_BRICK_STAIRS;
	public static final DeferredBlock<Block> SNOW_BRICK_WALL;
	public static final DeferredBlock<Block> PACKED_ICE_BRICKS;
	public static final DeferredBlock<Block> PACKED_ICE_BRICK_STAIRS;
	public static final DeferredBlock<Block> PACKED_ICE_BRICK_SLAB;
	public static final DeferredBlock<Block> PACKED_ICE_BRICK_WALL;
	public static final DeferredBlock<Block> CHISELED_PACKED_ICE;
	public static final DeferredBlock<Block> FIR_LOG;
	public static final DeferredBlock<Block> FIR_WOOD;
	public static final DeferredBlock<Block> STRIPPED_FIR_LOG;
	public static final DeferredBlock<Block> STRIPPED_FIR_WOOD;
	public static final DeferredBlock<Block> FIR_PLANKS;
	public static final DeferredBlock<Block> FIR_LEAVES;
	public static final DeferredBlock<Block> FIR_STAIRS;
	public static final DeferredBlock<Block> FIR_SLAB;
	public static final DeferredBlock<Block> FIR_FENCE;
	public static final DeferredBlock<Block> FIR_FENCE_GATE;
	public static final DeferredBlock<Block> FIR_DOOR;
	public static final DeferredBlock<Block> FIR_TRAPDOOR;
	public static final DeferredBlock<Block> FIR_PRESSURE_PLATE;
	public static final DeferredBlock<Block> FIR_BUTTON;
	public static final DeferredBlock<Block> FIR_SIGN;
	public static final DeferredBlock<Block> FIR_WALL_SIGN;
	public static final DeferredBlock<Block> FIR_HANGING_SIGN;
	public static final DeferredBlock<Block> FIR_WALL_HANGING_SIGN;
	public static final DeferredBlock<Block> FIR_SAPLING;
	static {
		SNOW_BRICKS = register("snow_bricks", SnowBricksBlock::new);
		SNOW_BRICK_SLAB = register("snow_brick_slab", SnowBrickSlabBlock::new);
		SNOW_BRICK_STAIRS = register("snow_brick_stairs", SnowBrickStairsBlock::new);
		SNOW_BRICK_WALL = register("snow_brick_wall", SnowBrickWallBlock::new);
		PACKED_ICE_BRICKS = register("packed_ice_bricks", PackedIceBricksBlock::new);
		PACKED_ICE_BRICK_STAIRS = register("packed_ice_brick_stairs", PackedIceBrickStairsBlock::new);
		PACKED_ICE_BRICK_SLAB = register("packed_ice_brick_slab", PackedIceBrickSlabBlock::new);
		PACKED_ICE_BRICK_WALL = register("packed_ice_brick_wall", PackedIceBrickWallBlock::new);
		CHISELED_PACKED_ICE = register("chiseled_packed_ice", ChiseledPackedIceBlock::new);
		FIR_LOG = register("fir_log", FirLogBlock::new);
		FIR_WOOD = register("fir_wood", FirWoodBlock::new);
		STRIPPED_FIR_LOG = register("stripped_fir_log", StrippedFirLogBlock::new);
		STRIPPED_FIR_WOOD = register("stripped_fir_wood", StrippedFirWoodBlock::new);
		FIR_PLANKS = register("fir_planks", FirPlanksBlock::new);
		FIR_LEAVES = register("fir_leaves", FirLeavesBlock::new);
		FIR_STAIRS = register("fir_stairs", FirStairsBlock::new);
		FIR_SLAB = register("fir_slab", FirSlabBlock::new);
		FIR_FENCE = register("fir_fence", FirFenceBlock::new);
		FIR_FENCE_GATE = register("fir_fence_gate", FirFenceGateBlock::new);
		FIR_DOOR = register("fir_door", FirDoorBlock::new);
		FIR_TRAPDOOR = register("fir_trapdoor", FirTrapdoorBlock::new);
		FIR_PRESSURE_PLATE = register("fir_pressure_plate", FirPressurePlateBlock::new);
		FIR_BUTTON = register("fir_button", FirButtonBlock::new);
		FIR_SIGN = register("fir_sign", FirSignBlock::new);
		FIR_WALL_SIGN = register("fir_wall_sign", FirWallSignBlock::new);
		FIR_HANGING_SIGN = register("fir_hanging_sign", FirHangingSignBlock::new);
		FIR_WALL_HANGING_SIGN = register("fir_wall_hanging_sign", FirWallHangingSignBlock::new);
		FIR_SAPLING = register("fir_sapling", FirSaplingBlock::new);
	}

	// Start of user code block custom blocks
	// End of user code block custom blocks
	private static <B extends Block> DeferredBlock<B> register(String name, Function<BlockBehaviour.Properties, ? extends B> supplier) {
		return REGISTRY.registerBlock(name, supplier);
	}

	@EventBusSubscriber(Dist.CLIENT)
	public static class BlocksClientSideHandler {
		@SubscribeEvent
		public static void clientSetup(FMLClientSetupEvent event) {
			Sheets.addWoodType(FreezeryModWoodTypes.FIR_SIGN_WOOD_TYPE);
			Sheets.addWoodType(FreezeryModWoodTypes.FIR_HANGING_SIGN_WOOD_TYPE);
		}
	}

	@SubscribeEvent
	public static void registerSigns(BlockEntityTypeAddBlocksEvent event) {
		event.modify(BlockEntityType.SIGN, FIR_SIGN.get(), FIR_WALL_SIGN.get());
		event.modify(BlockEntityType.HANGING_SIGN, FIR_HANGING_SIGN.get(), FIR_WALL_HANGING_SIGN.get());
	}
}