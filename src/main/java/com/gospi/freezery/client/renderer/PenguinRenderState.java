package com.gospi.freezery.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class PenguinRenderState extends LivingEntityRenderState {
	/** 0..1 — плывёт (тело горизонтально). */
	public float swim;
	/** 0..1 — упал на живот. */
	public float fall;
	/** 0..1 — прыжок из воды. */
	public float leap;
	/** Вертикальная скорость (для наклона в прыжке). */
	public float vy;
}