package com.gospi.freezery.entity;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.level.ServerLevel;

import java.util.EnumSet;

/**
 * Дальняя атака Freeze: пока цель в 3..16 блоках и видна — держит дистанцию,
 * заряжает шар (windup, кубики разгоняются) и стреляет. Ближе 3 блоков в дело вступает ближний бой.
 */
public class IceBallAttackGoal extends Goal {
	private static final double MIN_RANGE_SQR = 3.0D * 3.0D;
	private static final double MAX_RANGE_SQR = 16.0D * 16.0D;
	private static final double APPROACH_SQR = 11.0D * 11.0D;
	private static final double RETREAT_SQR = 6.0D * 6.0D;
	private static final int WINDUP_TICKS = 18;
	private static final int COOLDOWN_TICKS = 45;

	private final FreezeEntity mob;
	private int cooldown = 20;
	private int windup = 0;
	private int repathDelay = 0;

	public IceBallAttackGoal(FreezeEntity mob) {
		this.mob = mob;
		this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
	}

	@Override
	public boolean canUse() {
		return this.inRange();
	}

	@Override
	public boolean canContinueToUse() {
		return this.inRange();
	}

	private boolean inRange() {
		LivingEntity target = this.mob.getTarget();
		if (target == null || !target.isAlive())
			return false;
		double distSqr = this.mob.distanceToSqr(target);
		return distSqr >= MIN_RANGE_SQR && distSqr <= MAX_RANGE_SQR && this.mob.getSensing().hasLineOfSight(target);
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void start() {
		this.cooldown = Math.max(this.cooldown, 10);
	}

	@Override
	public void stop() {
		this.windup = 0;
		this.mob.setCharging(false);
		this.mob.getNavigation().stop();
	}

	@Override
	public void tick() {
		LivingEntity target = this.mob.getTarget();
		if (target == null)
			return;
		this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);

		// Зарядка: стоим на месте, анимация "сжатия" идёт на клиенте по флагу charging
		if (this.windup > 0) {
			this.mob.getNavigation().stop();
			if (--this.windup == 0) {
				this.shoot(target);
				this.mob.setCharging(false);
				this.cooldown = COOLDOWN_TICKS;
			}
			return;
		}

		if (--this.repathDelay <= 0) {
			this.repathDelay = 8;
			double distSqr = this.mob.distanceToSqr(target);
			if (distSqr > APPROACH_SQR) {
				this.mob.getNavigation().moveTo(target, 1.0D);
			} else if (distSqr < RETREAT_SQR) {
				Vec3 away = DefaultRandomPos.getPosAway(this.mob, 8, 4, target.position());
				if (away != null)
					this.mob.getNavigation().moveTo(away.x, away.y, away.z, 1.1D);
			} else {
				this.mob.getNavigation().stop();
			}
		}

		if (this.cooldown > 0) {
			this.cooldown--;
		} else {
			this.windup = WINDUP_TICKS;
			this.mob.setCharging(true);
			this.mob.playSound(SoundEvents.PLAYER_HURT_FREEZE, 0.8F, 1.5F);
		}
	}

	private void shoot(LivingEntity target) {
		if (!(this.mob.level() instanceof ServerLevel level))
			return;
		IceBallProjectile ball = new IceBallProjectile(level, this.mob, IceBallProjectile.defaultStack());
		double dx = target.getX() - this.mob.getX();
		double dy = target.getEyeY() - ball.getY();
		double dz = target.getZ() - this.mob.getZ();
		double flat = Math.sqrt(dx * dx + dz * dz);
		// небольшая добавка вверх под гравитацию снаряда
		ball.shoot(dx, dy + flat * 0.04D, dz, 1.6F, 3.0F);
		this.mob.swing(InteractionHand.MAIN_HAND);
		this.mob.playSound(SoundEvents.SNOW_GOLEM_SHOOT, 1.0F, 0.4F / (this.mob.getRandom().nextFloat() * 0.4F + 0.8F));
		level.addFreshEntity(ball);
	}
}