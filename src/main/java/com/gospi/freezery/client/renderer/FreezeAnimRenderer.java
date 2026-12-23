package com.gospi.freezery.client.renderer;

import net.minecraft.util.Mth;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

import com.gospi.freezery.entity.FreezeEntity;
import com.gospi.freezery.client.model.FreezeAnimModel;

public class FreezeAnimRenderer extends MobRenderer<FreezeEntity, FreezeRenderState, FreezeAnimModel> {
	private final Identifier entityTexture = Identifier.parse("freezery:textures/entities/freeze.png");

	public FreezeAnimRenderer(EntityRendererProvider.Context context) {
		super(context, new FreezeAnimModel(context.bakeLayer(FreezeAnimModel.LAYER_LOCATION)), 0.5f);
	}

	@Override
	public FreezeRenderState createRenderState() {
		return new FreezeRenderState();
	}

	@Override
	public void extractRenderState(FreezeEntity entity, FreezeRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.orbit = Mth.lerp(partialTicks, entity.orbitAnimO, entity.orbitAnim);
		state.charge = Mth.lerp(partialTicks, entity.chargeAnimO, entity.chargeAnim);
		state.recoil = entity.getAttackAnim(partialTicks);
		state.deathTicks = entity.deathTime > 0 ? entity.deathTime + partialTicks : 0.0F;
	}

	/** Парящий элементаль не должен падать на бок при смерти — вместо этого разлетаются кубики. */
	@Override
	protected float getFlipDegrees() {
		return 0.0F;
	}

	@Override
	public Identifier getTextureLocation(FreezeRenderState state) {
		return entityTexture;
	}
}