package com.gospi.freezery.client.renderer;

import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

import com.gospi.freezery.entity.OwlEntity;
import com.gospi.freezery.client.model.ModelOwl;

public class OwlRenderer extends MobRenderer<OwlEntity, LivingEntityRenderState, ModelOwl> {
	private final Identifier entityTexture = Identifier.parse("freezery:textures/entities/owl.png");

	public OwlRenderer(EntityRendererProvider.Context context) {
		super(context, new ModelOwl(context.bakeLayer(ModelOwl.LAYER_LOCATION)), 0.5f);
	}

	@Override
	public LivingEntityRenderState createRenderState() {
		return new LivingEntityRenderState();
	}

	@Override
	public void extractRenderState(OwlEntity entity, LivingEntityRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
	}

	@Override
	public Identifier getTextureLocation(LivingEntityRenderState state) {
		return entityTexture;
	}
}