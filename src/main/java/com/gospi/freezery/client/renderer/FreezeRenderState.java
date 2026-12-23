package com.gospi.freezery.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class FreezeRenderState extends LivingEntityRenderState {
	/** Накопленный угол вращения колец кубиков (рад). */
	public float orbit;
	/** 0..1 — заряд шара (кубики сжимаются и разгоняются). */
	public float charge;
	/** 0..1 — прогресс взмаха после выстрела (отдача). */
	public float recoil;
	/** Тики с начала смерти (0 пока жив). */
	public float deathTicks;
}