package com.gospi.freezery;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;

import com.gospi.freezery.entity.IceologerEntity;
import com.gospi.freezery.entity.ai.IceologerCastGoal;
import com.gospi.freezery.entity.ai.IceologerMoveGoal;

/**
 * IceologerEntity генерируется MCreator, поэтому ИИ и размер добавляем снаружи: при входе моба в мир.
 */
@EventBusSubscriber(modid = FreezeryContent.MODID)
public class IceologerAIHandler {
	/** На сколько блоков хитбокс выше, чем задан в MCreator. */
	private static final float EXTRA_HEIGHT = 0.3F;

	@SubscribeEvent
	public static void onJoin(EntityJoinLevelEvent event) {
		if (event.getLevel().isClientSide())
			return;
		if (!(event.getEntity() instanceof IceologerEntity m))
			return;

		// хитбокс +0.3 по высоте: через атрибут размера (рендерер компенсирует масштаб модели)
		AttributeInstance scale = m.getAttribute(Attributes.SCALE);
		float h = m.getType().getHeight();
		if (scale != null && h > 0)
			scale.setBaseValue((h + EXTRA_HEIGHT) / h);

		boolean already = m.goalSelector.getAvailableGoals().stream().anyMatch(w -> w.getGoal() instanceof IceologerCastGoal);
		if (already)
			return;
		m.goalSelector.removeAllGoals(g -> g instanceof MeleeAttackGoal);
		m.goalSelector.addGoal(0, new IceologerCastGoal(m));
		m.goalSelector.addGoal(1, new IceologerMoveGoal(m));
		m.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(m, LivingEntity.class, 10, true, false,
				(t, lvl) -> t.getType() == EntityType.PLAYER || t.getType() == EntityType.VILLAGER || t.getType() == EntityType.WANDERING_TRADER || t.getType() == EntityType.IRON_GOLEM));
	}
}