package com.gospi.freezery.client.renderer;

import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

import com.gospi.freezery.entity.PenguinEntity;
import com.gospi.freezery.client.model.ModelPenguin;

public class PenguinRenderer extends MobRenderer<PenguinEntity, LivingEntityRenderState, ModelPenguin> {
	private final Identifier entityTexture = Identifier.parse("freezery:textures/entities/penguin.png");

	public PenguinRenderer(EntityRendererProvider.Context context) {
		super(context, new ModelPenguin(context.bakeLayer(ModelPenguin.LAYER_LOCATION)), 0.5f);
	}

	@Override
	public LivingEntityRenderState createRenderState() {
		return new LivingEntityRenderState();
	}

	@Override
	public void extractRenderState(PenguinEntity entity, LivingEntityRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
	}

	@Override
	public Identifier getTextureLocation(LivingEntityRenderState state) {
		return entityTexture;
	}
}