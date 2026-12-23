/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package com.gospi.freezery.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;

import com.gospi.freezery.FreezeryMod;

@EventBusSubscriber
public class FreezeryModTabs {
	public static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FreezeryMod.MODID);
	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ELEMETUM_FREEZERY = REGISTRY.register("elemetum_freezery",
			() -> CreativeModeTab.builder().title(Component.translatable("item_group.freezery.elemetum_freezery")).icon(() -> new ItemStack(FreezeryModItems.ICE_BALL.get())).displayItems((parameters, tabData) -> {
				tabData.accept(FreezeryModItems.FREEZE_SPAWN_EGG.get());
				tabData.accept(FreezeryModBlocks.SNOW_BRICKS.get().asItem());
				tabData.accept(FreezeryModBlocks.SNOW_BRICK_STAIRS.get().asItem());
				tabData.accept(FreezeryModBlocks.SNOW_BRICK_SLAB.get().asItem());
				tabData.accept(FreezeryModBlocks.SNOW_BRICK_WALL.get().asItem());
				tabData.accept(FreezeryModBlocks.PACKED_ICE_BRICKS.get().asItem());
				tabData.accept(FreezeryModBlocks.PACKED_ICE_BRICK_STAIRS.get().asItem());
				tabData.accept(FreezeryModBlocks.PACKED_ICE_BRICK_SLAB.get().asItem());
				tabData.accept(FreezeryModBlocks.PACKED_ICE_BRICK_WALL.get().asItem());
				tabData.accept(FreezeryModBlocks.CHISELED_PACKED_ICE.get().asItem());
				tabData.accept(FreezeryModBlocks.FIR_LOG.get().asItem());
				tabData.accept(FreezeryModBlocks.FIR_WOOD.get().asItem());
				tabData.accept(FreezeryModBlocks.STRIPPED_FIR_LOG.get().asItem());
				tabData.accept(FreezeryModBlocks.STRIPPED_FIR_WOOD.get().asItem());
				tabData.accept(FreezeryModBlocks.FIR_PLANKS.get().asItem());
				tabData.accept(FreezeryModBlocks.FIR_LEAVES.get().asItem());
				tabData.accept(FreezeryModBlocks.FIR_STAIRS.get().asItem());
				tabData.accept(FreezeryModBlocks.FIR_SLAB.get().asItem());
				tabData.accept(FreezeryModBlocks.FIR_FENCE.get().asItem());
				tabData.accept(FreezeryModBlocks.FIR_FENCE_GATE.get().asItem());
				tabData.accept(FreezeryModBlocks.FIR_DOOR.get().asItem());
				tabData.accept(FreezeryModBlocks.FIR_TRAPDOOR.get().asItem());
				tabData.accept(FreezeryModBlocks.FIR_PRESSURE_PLATE.get().asItem());
				tabData.accept(FreezeryModBlocks.FIR_BUTTON.get().asItem());
				tabData.accept(FreezeryModBlocks.FIR_SIGN.get().asItem());
				tabData.accept(FreezeryModBlocks.FIR_HANGING_SIGN.get().asItem());
				tabData.accept(FreezeryModItems.FIR_BOAT.get());
				tabData.accept(FreezeryModItems.FIR_CHEST_BOAT.get());
				tabData.accept(FreezeryModBlocks.FIR_SAPLING.get().asItem());
				tabData.accept(FreezeryModItems.PENGUIN_SPAWN_EGG.get());
				tabData.accept(FreezeryModItems.ICEOLOGER_SPAWN_EGG.get());
				tabData.accept(FreezeryModItems.OWL_SPAWN_EGG.get());
			}).build());

	@SubscribeEvent
	public static void buildTabContentsVanilla(BuildCreativeModeTabContentsEvent tabData) {
		if (tabData.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
			tabData.accept(FreezeryModItems.FREEZE_SPAWN_EGG.get());
			tabData.accept(FreezeryModItems.PENGUIN_SPAWN_EGG.get());
			tabData.accept(FreezeryModItems.ICEOLOGER_SPAWN_EGG.get());
			tabData.accept(FreezeryModItems.OWL_SPAWN_EGG.get());
		} else if (tabData.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
			tabData.accept(FreezeryModBlocks.FIR_LEAVES.get().asItem());
			tabData.accept(FreezeryModBlocks.FIR_SAPLING.get().asItem());
		} else if (tabData.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
			tabData.accept(FreezeryModBlocks.FIR_SIGN.get().asItem());
			tabData.accept(FreezeryModBlocks.FIR_HANGING_SIGN.get().asItem());
		} else if (tabData.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
			tabData.accept(FreezeryModItems.FIR_BOAT.get());
			tabData.accept(FreezeryModItems.FIR_CHEST_BOAT.get());
		} else if (tabData.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
			tabData.accept(FreezeryModBlocks.SNOW_BRICKS.get().asItem());
			tabData.accept(FreezeryModBlocks.SNOW_BRICK_STAIRS.get().asItem());
			tabData.accept(FreezeryModBlocks.SNOW_BRICK_SLAB.get().asItem());
			tabData.accept(FreezeryModBlocks.SNOW_BRICK_WALL.get().asItem());
			tabData.accept(FreezeryModBlocks.PACKED_ICE_BRICKS.get().asItem());
			tabData.accept(FreezeryModBlocks.PACKED_ICE_BRICK_STAIRS.get().asItem());
			tabData.accept(FreezeryModBlocks.PACKED_ICE_BRICK_SLAB.get().asItem());
			tabData.accept(FreezeryModBlocks.PACKED_ICE_BRICK_WALL.get().asItem());
			tabData.accept(FreezeryModBlocks.CHISELED_PACKED_ICE.get().asItem());
			tabData.accept(FreezeryModBlocks.FIR_LOG.get().asItem());
			tabData.accept(FreezeryModBlocks.FIR_WOOD.get().asItem());
			tabData.accept(FreezeryModBlocks.STRIPPED_FIR_LOG.get().asItem());
			tabData.accept(FreezeryModBlocks.STRIPPED_FIR_WOOD.get().asItem());
			tabData.accept(FreezeryModBlocks.FIR_PLANKS.get().asItem());
			tabData.accept(FreezeryModBlocks.FIR_STAIRS.get().asItem());
			tabData.accept(FreezeryModBlocks.FIR_SLAB.get().asItem());
			tabData.accept(FreezeryModBlocks.FIR_FENCE.get().asItem());
			tabData.accept(FreezeryModBlocks.FIR_FENCE_GATE.get().asItem());
			tabData.accept(FreezeryModBlocks.FIR_DOOR.get().asItem());
			tabData.accept(FreezeryModBlocks.FIR_TRAPDOOR.get().asItem());
			tabData.accept(FreezeryModBlocks.FIR_PRESSURE_PLATE.get().asItem());
			tabData.accept(FreezeryModBlocks.FIR_BUTTON.get().asItem());
		}
	}
}