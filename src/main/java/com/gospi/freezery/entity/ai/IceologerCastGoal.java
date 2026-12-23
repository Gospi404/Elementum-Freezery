package com.gospi.freezery.entity.ai;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.gospi.freezery.FreezeryContent;
import com.gospi.freezery.IceVisuals;

/**
 * Способности криоманта:
 *  1) ICE SPIKES - ряд ледяных столбов (настоящие блоки) вырывается из земли к цели;
 *  2) ICE CHUNKS - над врагом возникают большие глыбы льда (блоки) и падают на него.
 * Синхронизация с клиентом (для анимации): isAggressive = идёт каст, isLeftHanded = каст глыб.
 */
public class IceologerCastGoal extends Goal {
	private enum Spell {
		SPIKES, CHUNKS
	}

	private record Impact(double x, double y, double z, int hitTick) {
	}

	private static final int SPIKE_WARMUP = 20;
	private static final int SPIKE_COUNT = 12;
	private static final int SPIKE_LIFE = 10;
	private static final int CHUNK_WARMUP = 25;
	private static final int CHUNK_COUNT = 3;
	private static final int CHUNK_GAP = 6;
	private static final int FALL_TIME = 18;

	private final PathfinderMob mob;
	private final List<Impact> impacts = new ArrayList<>();
	private long nextCastTime = 0;
	private Spell spell = Spell.SPIKES;
	private int tick;
	private int endTick;
	private double dirX, dirZ;

	public IceologerCastGoal(PathfinderMob mob) {
		this.mob = mob;
		this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public boolean canUse() {
		LivingEntity target = mob.getTarget();
		if (target == null || !target.isAlive())
			return false;
		if (mob.level().getGameTime() < nextCastTime)
			return false;
		return mob.distanceTo(target) <= 18.0F && mob.getSensing().hasLineOfSight(target);
	}

	@Override
	public boolean canContinueToUse() {
		return mob.isAlive() && tick < endTick;
	}

	@Override
	public void start() {
		LivingEntity target = mob.getTarget();
		tick = 0;
		impacts.clear();
		double dx = target != null ? target.getX() - mob.getX() : 0;
		double dz = target != null ? target.getZ() - mob.getZ() : 1;
		double len = Math.sqrt(dx * dx + dz * dz);
		if (len < 1.0E-4) {
			dx = 0;
			dz = 1;
			len = 1;
		}
		dirX = dx / len;
		dirZ = dz / len;
		spell = (len < 5 || (len < 12 && mob.getRandom().nextFloat() < 0.6F)) ? Spell.SPIKES : Spell.CHUNKS;
		endTick = spell == Spell.SPIKES ? SPIKE_WARMUP + SPIKE_COUNT + SPIKE_LIFE + 2 : CHUNK_WARMUP + (CHUNK_COUNT - 1) * CHUNK_GAP + FALL_TIME + 8;
		mob.setLeftHanded(spell == Spell.CHUNKS); // флаг для клиента: какая анимация
		mob.setAggressive(true);
		mob.getNavigation().stop();
		mob.level().playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.EVOKER_PREPARE_ATTACK, SoundSource.HOSTILE, 1.0F, 1.2F);
	}

	@Override
	public void tick() {
		if (!(mob.level() instanceof ServerLevel level))
			return;
		tick++;
		mob.getNavigation().stop();
		LivingEntity target = mob.getTarget();
		if (target != null)
			mob.getLookControl().setLookAt(target, 30.0F, 30.0F);

		int warmup = spell == Spell.SPIKES ? SPIKE_WARMUP : CHUNK_WARMUP;
		if (tick < warmup) {
			if (tick % 2 == 0)
				level.sendParticles(ParticleTypes.SNOWFLAKE, mob.getX(), mob.getY() + 2.0, mob.getZ(), 4, 0.5, 0.3, 0.5, 0.02);
		}
		if (tick == warmup)
			level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.HOSTILE, 1.0F, 1.0F);

		if (spell == Spell.SPIKES)
			tickSpikes(level);
		else
			tickChunks(level, target);
	}

	@Override
	public void stop() {
		mob.setAggressive(false);
		mob.setLeftHanded(false);
		impacts.clear();
		nextCastTime = mob.level().getGameTime() + 70 + mob.getRandom().nextInt(50);
	}

	// ---------- ледяные шипы ----------
	private void tickSpikes(ServerLevel level) {
		int i = tick - SPIKE_WARMUP;
		if (i < 0 || i >= SPIKE_COUNT)
			return;
		double dist = 1.5 + i * 1.4;
		double x = mob.getX() + dirX * dist;
		double z = mob.getZ() + dirZ * dist;
		double y = groundY(level, x, mob.getY() + 1, z);
		if (Double.isNaN(y))
			return;
		BlockPos p = BlockPos.containing(x, y, z);
		// столб из двух блоков: нижний стоит, верхний вырывается вверх
		IceVisuals.spawn(level, p, Blocks.BLUE_ICE.defaultBlockState(), x, y, z, 0.0, SPIKE_LIFE);
		IceVisuals.spawn(level, p, Blocks.PACKED_ICE.defaultBlockState(), x, y, z, 0.2, SPIKE_LIFE);
		level.sendParticles(ParticleTypes.SNOWFLAKE, x, y + 1, z, 10, 0.3, 0.6, 0.3, 0.05);
		level.playSound(null, x, y, z, SoundEvents.POWDER_SNOW_BREAK, SoundSource.HOSTILE, 1.0F, 0.8F);
		AABB box = new AABB(x - 0.6, y - 0.1, z - 0.6, x + 0.6, y + 2.4, z + 0.6);
		for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, this::canHurt))
			freezeHit(level, e, 5.0F, 100, 1);
	}

	// ---------- ледяные глыбы над врагом ----------
	private void tickChunks(ServerLevel level, LivingEntity target) {
		for (int i = 0; i < CHUNK_COUNT; i++) {
			if (tick == CHUNK_WARMUP + i * CHUNK_GAP)
				spawnChunk(level, target, i);
		}
		for (Impact im : impacts) {
			if (tick < im.hitTick() && tick % 3 == 0) {
				level.sendParticles(ParticleTypes.SNOWFLAKE, im.x(), im.y() + 0.1, im.z(), 8, 1.0, 0.0, 1.0, 0.0);
			} else if (tick == im.hitTick()) {
				level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BLUE_ICE.defaultBlockState()), im.x(), im.y() + 0.3, im.z(), 60, 0.8, 0.3, 0.8, 0.2);
				level.sendParticles(ParticleTypes.CLOUD, im.x(), im.y() + 0.3, im.z(), 10, 0.8, 0.2, 0.8, 0.05);
				level.playSound(null, im.x(), im.y(), im.z(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.2F, 0.7F);
				level.playSound(null, im.x(), im.y(), im.z(), SoundEvents.PLAYER_HURT_FREEZE, SoundSource.HOSTILE, 1.0F, 0.8F);
				AABB box = new AABB(im.x() - 2, im.y() - 0.5, im.z() - 2, im.x() + 2, im.y() + 3, im.z() + 2);
				for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, this::canHurt))
					freezeHit(level, e, 6.0F, 140, 2);
			}
		}
	}

	private void spawnChunk(ServerLevel level, LivingEntity target, int index) {
		Vec3 c = target != null ? target.position() : mob.position().add(dirX * 8, 0, dirZ * 8);
		double x = c.x + (index == 0 ? 0 : (mob.getRandom().nextDouble() - 0.5) * 5);
		double z = c.z + (index == 0 ? 0 : (mob.getRandom().nextDouble() - 0.5) * 5);
		double gy = groundY(level, x, c.y, z);
		boolean ground = !Double.isNaN(gy);
		if (!ground)
			gy = c.y;
		int hit = tick + FALL_TIME;
		impacts.add(new Impact(x, gy, z, hit));
		level.sendParticles(ParticleTypes.SNOWFLAKE, x, gy + 0.1, z, 14, 1.0, 0.0, 1.0, 0.0);

		int clear = ground ? clearHeight(level, x, gy, z, 12) : 0;
		if (clear < 5)
			return; // нет места над головой - только удар частицами
		int h = Math.min(clear - 2, 10);
		double startY = gy + h;
		double dist = startY - (gy + 0.15);
		// суммарный путь с учётом сопротивления 0.98/тик
		double v0 = dist * 0.02 / (1.0 - Math.pow(0.98, FALL_TIME));
		BlockPos base = BlockPos.containing(x, startY, z);
		// глыба из двух блоков: голубой лёд внизу, плотный сверху
		IceVisuals.spawn(level, base, Blocks.BLUE_ICE.defaultBlockState(), x, startY, z, -v0, FALL_TIME);
		IceVisuals.spawn(level, base.above(), Blocks.PACKED_ICE.defaultBlockState(), x, startY + 1, z, -v0, FALL_TIME);
		level.playSound(null, x, startY, z, SoundEvents.POWDER_SNOW_BREAK, SoundSource.HOSTILE, 1.0F, 0.6F);
	}

	// ---------- утилиты ----------
	private boolean canHurt(LivingEntity e) {
		return e != mob && e.isAlive() && !(e instanceof Raider);
	}

	private void freezeHit(ServerLevel level, LivingEntity e, float damage, int duration, int slowAmp) {
		if (e.hurtServer(level, mob.damageSources().indirectMagic(mob, mob), damage)) {
			e.addEffect(new MobEffectInstance(FreezeryContent.FREEZING, duration));
			e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, duration, slowAmp));
			e.setTicksFrozen(Math.max(e.getTicksFrozen(), e.getTicksRequiredToFreeze() + 40));
		}
	}

	/** Y "ног" над твёрдой землёй (ищем вниз до 8 блоков), NaN если земли нет. */
	private static double groundY(ServerLevel level, double x, double refY, double z) {
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(Mth.floor(x), Mth.floor(refY) + 1, Mth.floor(z));
		for (int i = 0; i < 8; i++) {
			BlockPos below = p.below();
			if (level.getBlockState(below).isFaceSturdy(level, below, Direction.UP))
				return p.getY();
			p.move(Direction.DOWN);
		}
		return Double.NaN;
	}

	/** Сколько блоков воздуха подряд над землёй (до max). */
	private static int clearHeight(ServerLevel level, double x, double y, double z, int max) {
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(Mth.floor(x), Mth.floor(y), Mth.floor(z));
		int n = 0;
		while (n < max && level.getBlockState(p).isAir()) {
			n++;
			p.move(Direction.UP);
		}
		return n;
	}
}