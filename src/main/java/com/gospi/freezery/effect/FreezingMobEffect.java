package com.gospi.freezery.effect;

import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.core.particles.ParticleTypes;

import com.gospi.freezery.FreezeryContent;

/**
 * Эффект "Заморозка": НЕ обездвиживает, а замораживает как порошковый снег —
 * синяя рамка и дрожь у игрока, лёгкое замедление и периодический урон от холода.
 */
public class FreezingMobEffect extends MobEffect {
	/** Замедление: -0.3 = на 30% медленнее. Поставь 0.0, если замедление не нужно. */
	private static final double SLOW_AMOUNT = -0.3;

	public FreezingMobEffect() {
		super(MobEffectCategory.HARMFUL, 0x8FD9FF);
		if (SLOW_AMOUNT != 0.0) {
			this.addAttributeModifier(Attributes.MOVEMENT_SPEED, id("freezing_speed"), SLOW_AMOUNT, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
		}
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(FreezeryContent.MODID, path);
	}

	/**
	 * Иммунитет к заморозке:
	 *  - горение (огонь растапливает лёд);
	 *  - любой элемент кожаной брони и "морозоустойчивые" мобы (как у порошкового снега) — это даёт ванильный canFreeze();
	 *  - сам Freeze (в FreezeEntity canFreeze() возвращает false).
	 */
	public static boolean isImmune(LivingEntity entity) {
		return entity.isOnFire() || !entity.canFreeze();
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
		return true;
	}

	@Override
	public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
		// false = эффект снимается
		if (isImmune(entity))
			return false;

		// Ванильная заморозка: синяя рамка, дрожь и урон от холода раз в 2 секунды
		entity.setTicksFrozen(Math.max(entity.getTicksFrozen(), entity.getTicksRequiredToFreeze() + 2));

		if (entity.tickCount % 4 == 0) {
			level.sendParticles(ParticleTypes.SNOWFLAKE, entity.getRandomX(0.6), entity.getRandomY(), entity.getRandomZ(0.6), 1, 0.0, 0.0, 0.0, 0.02);
		}
		return true;
	}
}