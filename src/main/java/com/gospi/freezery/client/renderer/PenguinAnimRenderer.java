package com.gospi.freezery.client.renderer;

import net.minecraft.util.Mth;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;

import com.gospi.freezery.entity.PenguinEntity;
import com.gospi.freezery.client.model.PenguinModelBase;
import com.gospi.freezery.client.model.PenguinKidAnimModel;
import com.gospi.freezery.client.model.PenguinAnimModel;

/** Рендерер пингвина: у взрослого и у детёныша свои модели и текстуры. */
public class PenguinAnimRenderer extends AgeableMobRenderer<PenguinEntity, PenguinRenderState, PenguinModelBase> {
	private static final Identifier ADULT_TEXTURE = Identifier.parse("freezery:textures/entities/penguin.png");
	/** Текстура детёныша. Если у тебя файл называется иначе — поменяй здесь. */
	private static final Identifier KID_TEXTURE = Identifier.parse("freezery:textures/entities/penguin_kid.png");

	public PenguinAnimRenderer(EntityRendererProvider.Context context) {
		super(context, new PenguinAnimModel(context.bakeLayer(PenguinAnimModel.LAYER_LOCATION)), new PenguinKidAnimModel(context.bakeLayer(PenguinKidAnimModel.LAYER_LOCATION)), 0.4f);
	}

	@Override
	public PenguinRenderState createRenderState() {
		return new PenguinRenderState();
	}

	@Override
	public void extractRenderState(PenguinEntity entity, PenguinRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.swim = Mth.lerp(partialTicks, entity.swimAnimO, entity.swimAnim);
		state.fall = Mth.lerp(partialTicks, entity.fallAnimO, entity.fallAnim);
		state.leap = Mth.lerp(partialTicks, entity.leapAnimO, entity.leapAnim);
		state.vy = (float) entity.getDeltaMovement().y;
	}

	@Override
	public Identifier getTextureLocation(PenguinRenderState state) {
		return state.isBaby ? KID_TEXTURE : ADULT_TEXTURE;
	}
}