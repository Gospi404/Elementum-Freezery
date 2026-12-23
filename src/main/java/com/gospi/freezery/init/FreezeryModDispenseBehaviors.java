/*
 *	MCreator note: This file will be REGENERATED on each build.
 */
package com.gospi.freezery.init;

import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.core.dispenser.BoatDispenseItemBehavior;

@EventBusSubscriber
public class FreezeryModDispenseBehaviors {
	@SubscribeEvent
	public static void init(FMLCommonSetupEvent event) {
		event.enqueueWork(() -> {
			DispenserBlock.registerBehavior(FreezeryModItems.FIR_BOAT.get(), new BoatDispenseItemBehavior(FreezeryModEntities.FIR_BOAT.get()));
			DispenserBlock.registerBehavior(FreezeryModItems.FIR_CHEST_BOAT.get(), new BoatDispenseItemBehavior(FreezeryModEntities.FIR_CHEST_BOAT.get()));
		});
	}
}