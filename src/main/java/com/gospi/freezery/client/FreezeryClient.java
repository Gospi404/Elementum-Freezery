package com.gospi.freezery.client;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.api.distmarker.Dist;

import net.minecraft.client.renderer.entity.ThrownItemRenderer;

import com.gospi.freezery.FreezeryContent;
import com.gospi.freezery.init.FreezeryModEntities;
import com.gospi.freezery.client.model.FreezeAnimModel;
import com.gospi.freezery.client.renderer.FreezeAnimRenderer;
import com.gospi.freezery.client.renderer.PenguinAnimRenderer;
import com.gospi.freezery.client.renderer.OwlAnimRenderer;
import com.gospi.freezery.client.renderer.IceologerAnimRenderer;
import com.gospi.freezery.client.model.OwlAnimModel;
import com.gospi.freezery.client.model.PenguinAnimModel;
import com.gospi.freezery.client.model.PenguinKidAnimModel;
import com.gospi.freezery.client.model.IceologerAnimModel;

@EventBusSubscriber(modid = FreezeryContent.MODID, value = Dist.CLIENT)
public class FreezeryClient {

	@SubscribeEvent
	public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
		event.registerLayerDefinition(FreezeAnimModel.LAYER_LOCATION, FreezeAnimModel::createBodyLayer);
		event.registerLayerDefinition(PenguinAnimModel.LAYER_LOCATION, PenguinAnimModel::createBodyLayer);
		event.registerLayerDefinition(PenguinKidAnimModel.LAYER_LOCATION, PenguinKidAnimModel::createBodyLayer);
		event.registerLayerDefinition(OwlAnimModel.LAYER_LOCATION, OwlAnimModel::createBodyLayer);
		event.registerLayerDefinition(IceologerAnimModel.LAYER_LOCATION, IceologerAnimModel::createBodyLayer);
	}

	// LOWEST = выполняется после генерируемой MCreator регистрации и перекрывает её рендерер для Freeze,
	// поэтому анимации не пропадают, даже если MCreator перегенерирует ModelFreeze/FreezeRenderer.
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(FreezeryContent.ICE_BALL_PROJECTILE.get(), ThrownItemRenderer::new);
		event.registerEntityRenderer(FreezeryModEntities.FREEZE.get(), FreezeAnimRenderer::new);
		event.registerEntityRenderer(FreezeryModEntities.PENGUIN.get(), PenguinAnimRenderer::new);
		event.registerEntityRenderer(FreezeryModEntities.OWL.get(), OwlAnimRenderer::new);
		event.registerEntityRenderer(FreezeryModEntities.ICEOLOGER.get(), IceologerAnimRenderer::new);
	}
}