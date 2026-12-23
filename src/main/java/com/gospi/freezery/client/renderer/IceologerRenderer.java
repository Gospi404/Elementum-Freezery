package com.gospi.freezery.client.renderer;

import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

import com.gospi.freezery.entity.IceologerEntity;
import com.gospi.freezery.client.model.ModelIceologer;

public class IceologerRenderer extends MobRenderer<IceologerEntity, LivingEntityRenderState, ModelIceologer> {
	private final Identifier entityTexture = Identifier.parse("freezery:textures/entities/iceologer.png");

	public IceologerRenderer(EntityRendererProvider.Context context) {
		super(context, new ModelIceologer(context.bakeLayer(ModelIceologer.LAYER_LOCATION)), 0.5f);
	}

	@Override
	public LivingEntityRenderState createRenderState() {
		return new LivingEntityRenderState();
	}

	@Override
	public void extractRenderState(IceologerEntity entity, LivingEntityRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
	}

	@Override
	public Identifier getTextureLocation(LivingEntityRenderState state) {
		return entityTexture;
	}
}