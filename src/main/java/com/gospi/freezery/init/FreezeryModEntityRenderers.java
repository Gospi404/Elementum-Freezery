/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package com.gospi.freezery.init;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.minecraft.client.renderer.entity.BoatRenderer;

import com.gospi.freezery.client.renderer.PenguinRenderer;
import com.gospi.freezery.client.renderer.OwlRenderer;
import com.gospi.freezery.client.renderer.IceologerRenderer;
import com.gospi.freezery.client.renderer.FreezeRenderer;

@EventBusSubscriber(Dist.CLIENT)
public class FreezeryModEntityRenderers {
	@SubscribeEvent
	public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(FreezeryModEntities.FREEZE.get(), FreezeRenderer::new);
		event.registerEntityRenderer(FreezeryModEntities.FIR_BOAT.get(), context -> new BoatRenderer(context, FreezeryModModels.FIR_BOAT_LAYER_LOCATION));
		event.registerEntityRenderer(FreezeryModEntities.FIR_CHEST_BOAT.get(), context -> new BoatRenderer(context, FreezeryModModels.FIR_CHEST_BOAT_LAYER_LOCATION));
		event.registerEntityRenderer(FreezeryModEntities.PENGUIN.get(), PenguinRenderer::new);
		event.registerEntityRenderer(FreezeryModEntities.ICEOLOGER.get(), IceologerRenderer::new);
		event.registerEntityRenderer(FreezeryModEntities.OWL.get(), OwlRenderer::new);
	}
}