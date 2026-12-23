/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package com.gospi.freezery.init;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.minecraft.resources.Identifier;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.model.geom.ModelLayerLocation;

import com.gospi.freezery.client.model.ModelPenguin_Kid;
import com.gospi.freezery.client.model.ModelPenguin;
import com.gospi.freezery.client.model.ModelOwl;
import com.gospi.freezery.client.model.ModelIceologer;
import com.gospi.freezery.client.model.ModelFreeze;

@EventBusSubscriber(Dist.CLIENT)
public class FreezeryModModels {
	public static final ModelLayerLocation FIR_BOAT_LAYER_LOCATION = new ModelLayerLocation(Identifier.parse("freezery:boat/fir_boat"), "main");
	public static final ModelLayerLocation FIR_CHEST_BOAT_LAYER_LOCATION = new ModelLayerLocation(Identifier.parse("freezery:chest_boat/fir_chest_boat"), "main");

	@SubscribeEvent
	public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
		event.registerLayerDefinition(ModelPenguin.LAYER_LOCATION, ModelPenguin::createBodyLayer);
		event.registerLayerDefinition(ModelOwl.LAYER_LOCATION, ModelOwl::createBodyLayer);
		event.registerLayerDefinition(ModelFreeze.LAYER_LOCATION, ModelFreeze::createBodyLayer);
		event.registerLayerDefinition(ModelIceologer.LAYER_LOCATION, ModelIceologer::createBodyLayer);
		event.registerLayerDefinition(ModelPenguin_Kid.LAYER_LOCATION, ModelPenguin_Kid::createBodyLayer);
		event.registerLayerDefinition(FIR_BOAT_LAYER_LOCATION, BoatModel::createBoatModel);
		event.registerLayerDefinition(FIR_CHEST_BOAT_LAYER_LOCATION, BoatModel::createChestBoatModel);
	}
}