package com.gospi.freezery.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class IceologerRenderState extends LivingEntityRenderState {
	public boolean casting;
	public boolean celebrating;
	/** true = каст ледяных глыб, false = ледяные шипы */
	public boolean chunks;
	/** сколько тиков идёт текущий каст (с долями) */
	public float castTicks;
}