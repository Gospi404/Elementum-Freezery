package com.gospi.freezery.client.renderer;

import net.minecraft.util.Mth;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

import com.gospi.freezery.entity.OwlEntity;
import com.gospi.freezery.client.model.OwlAnimModel;

public class OwlAnimRenderer extends MobRenderer<OwlEntity, OwlRenderState, OwlAnimModel> {
	private static final Identifier TEXTURE = Identifier.parse("freezery:textures/entities/owl.png");

	public OwlAnimRenderer(EntityRendererProvider.Context context) {
		super(context, new OwlAnimModel(context.bakeLayer(OwlAnimModel.LAYER_LOCATION)), 0.35f);
	}

	@Override
	public OwlRenderState createRenderState() {
		return new OwlRenderState();
	}

	@Override
	public void extractRenderState(OwlEntity entity, OwlRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.fly = Mth.lerp(partialTicks, entity.flyAnimO, entity.flyAnim);
		state.sleep = Mth.lerp(partialTicks, entity.sleepAnimO, entity.sleepAnim);
		state.hoot = Mth.lerp(partialTicks, entity.hootAnimO, entity.hootAnim);
		state.flap = Mth.lerp(partialTicks, entity.flapAnimO, entity.flapAnim);
		state.vy = (float) entity.getDeltaMovement().y;
	}

	@Override
	public Identifier getTextureLocation(OwlRenderState state) {
		return TEXTURE;
	}
}