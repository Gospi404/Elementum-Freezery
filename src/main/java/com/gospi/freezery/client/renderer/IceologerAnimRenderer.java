package com.gospi.freezery.client.renderer;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

import com.gospi.freezery.client.model.IceologerAnimModel;
import com.gospi.freezery.entity.IceologerEntity;

public class IceologerAnimRenderer extends MobRenderer<IceologerEntity, IceologerRenderState, IceologerAnimModel> {
	private static final Identifier TEXTURE = Identifier.parse("freezery:textures/entities/iceologer.png");
	/** тик начала каста на клиенте, для плавных фаз анимации */
	private final Map<IceologerEntity, Integer> castStart = new WeakHashMap<>();

	public IceologerAnimRenderer(EntityRendererProvider.Context context) {
		super(context, new IceologerAnimModel(context.bakeLayer(IceologerAnimModel.LAYER_LOCATION)), 0.5f);
	}

	@Override
	public IceologerRenderState createRenderState() {
		return new IceologerRenderState();
	}

	@Override
	public void extractRenderState(IceologerEntity entity, IceologerRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		// хитбокс увеличен атрибутом размера, а модель оставляем прежнего размера
		state.scale = 1.0F;
		state.celebrating = entity.isCelebrating();
		state.casting = entity.isAggressive();
		state.chunks = entity.isLeftHanded();
		if (state.casting) {
			int start = castStart.computeIfAbsent(entity, e -> e.tickCount);
			state.castTicks = entity.tickCount - start + partialTicks;
		} else {
			castStart.remove(entity);
			state.castTicks = 0.0F;
		}
	}

	@Override
	public Identifier getTextureLocation(IceologerRenderState state) {
		return TEXTURE;
	}
}