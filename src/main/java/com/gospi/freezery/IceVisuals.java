package com.gospi.freezery;

import java.util.ArrayList;
import java.util.List;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Настоящие ледяные блоки для магии криоманта: FallingBlockEntity без физики и гравитации.
 * Они никогда не становятся блоками в мире, а сами удаляются по таймеру (с осколками).
 * Если сервер закрылся раньше срока, оставшиеся блоки удаляются при загрузке (по тегу).
 */
@EventBusSubscriber(modid = FreezeryContent.MODID)
public class IceVisuals {
	public static final String TAG = "freezery_ice";

	private record Entry(FallingBlockEntity entity, int removeTick) {
	}

	private static final List<Entry> ENTRIES = new ArrayList<>();

	/** airPos ОБЯЗАТЕЛЬНО воздух (fall() заменяет блок в этой позиции). vy - скорость по Y в блоках/тик. */
	public static void spawn(ServerLevel level, BlockPos airPos, BlockState state, double x, double y, double z, double vy, int lifeTicks) {
		if (!level.getBlockState(airPos).isAir())
			return;
		FallingBlockEntity fb = FallingBlockEntity.fall(level, airPos, state);
		fb.noPhysics = true;
		fb.setNoGravity(true);
		fb.addTag(TAG);
		fb.setPos(x, y, z);
		fb.setDeltaMovement(0, vy, 0);
		fb.push(0, 0, 0); // триггер синхронизации скорости с клиентами
		ENTRIES.add(new Entry(fb, level.getServer().getTickCount() + lifeTicks));
	}

	@SubscribeEvent
	public static void onServerTick(ServerTickEvent.Post event) {
		if (ENTRIES.isEmpty())
			return;
		int now = event.getServer().getTickCount();
		ENTRIES.removeIf(en -> {
			FallingBlockEntity e = en.entity();
			if (e.isRemoved())
				return true;
			if (now < en.removeTick())
				return false;
			if (e.level() instanceof ServerLevel sl) {
				sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, e.getBlockState()), e.getX(), e.getY() + 0.5, e.getZ(), 14, 0.3, 0.3, 0.3, 0.1);
				sl.playSound(null, e.getX(), e.getY(), e.getZ(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 0.4F, 1.5F);
			}
			e.discard();
			return true;
		});
	}

	@SubscribeEvent
	public static void onJoin(EntityJoinLevelEvent event) {
		if (!event.getLevel().isClientSide() && event.getEntity() instanceof FallingBlockEntity fb && fb.entityTags().contains(TAG))
			event.setCanceled(true);
	}
}