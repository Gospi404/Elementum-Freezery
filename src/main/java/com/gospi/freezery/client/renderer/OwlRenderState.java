package com.gospi.freezery.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class OwlRenderState extends LivingEntityRenderState {
	/** 0..1 — в полёте. */
	public float fly;
	/** 0..1 — спит. */
	public float sleep;
	/** 0..1 — ухает. */
	public float hoot;
	/** Накопленная фаза взмахов крыльев (рад). */
	public float flap;
	/** Вертикальная скорость (наклон и планирование). */
	public float vy;
}