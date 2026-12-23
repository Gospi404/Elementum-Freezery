package com.gospi.freezery.entity;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;

import java.util.EnumSet;
import java.util.List;

/** Особые цели пингвина: падения, прыжки из воды, стая и сопровождение лодок. */
public final class PenguinGoals {
	private PenguinGoals() {
	}

	/** Неуклюжая походка: на ходу иногда падает на живот, барахтается и встаёт. */
	public static class TripGoal extends Goal {
		private final PenguinEntity penguin;
		private int ticks;

		public TripGoal(PenguinEntity penguin) {
			this.penguin = penguin;
			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
		}

		@Override
		public boolean canUse() {
			if (this.penguin.getPoseState() != PenguinEntity.STATE_NORMAL || !this.penguin.onGround() || this.penguin.isInWater())
				return false;
			Vec3 motion = this.penguin.getDeltaMovement();
			double horizontal = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
			return horizontal > 0.02D && this.penguin.getRandom().nextInt(PenguinEntity.TRIP_CHANCE) == 0;
		}

		@Override
		public boolean canContinueToUse() {
			return this.ticks > 0 && !this.penguin.isInWater();
		}

		@Override
		public void start() {
			this.ticks = 30 + this.penguin.getRandom().nextInt(30);
			this.penguin.setPoseState(PenguinEntity.STATE_FALLEN);
			this.penguin.getNavigation().stop();
		}

		@Override
		public void tick() {
			this.ticks--;
			this.penguin.getNavigation().stop();
		}

		@Override
		public void stop() {
			this.penguin.setPoseState(PenguinEntity.STATE_NORMAL);
		}
	}

	/** Как дельфин: иногда выпрыгивает из воды дугой. */
	public static class LeapGoal extends Goal {
		private final PenguinEntity penguin;
		private int ticks;

		public LeapGoal(PenguinEntity penguin) {
			this.penguin = penguin;
			this.setFlags(EnumSet.noneOf(Goal.Flag.class));
		}

		@Override
		public boolean canUse() {
			return !this.penguin.isBaby() && this.penguin.isInWater() && this.penguin.getPoseState() == PenguinEntity.STATE_NORMAL
					&& this.penguin.level().getFluidState(this.penguin.blockPosition().above()).isEmpty() && this.penguin.getRandom().nextInt(PenguinEntity.LEAP_CHANCE) == 0;
		}

		@Override
		public boolean canContinueToUse() {
			return this.ticks < 6 || (!this.penguin.onGround() && !this.penguin.isInWater());
		}

		@Override
		public void start() {
			this.ticks = 0;
			Vec3 look = this.penguin.getLookAngle();
			this.penguin.setDeltaMovement(look.x * 0.45D, 0.62D, look.z * 0.45D);
			this.penguin.setPoseState(PenguinEntity.STATE_LEAPING);
			if (this.penguin.level() instanceof ServerLevel level) {
				level.sendParticles(ParticleTypes.SPLASH, this.penguin.getX(), this.penguin.getY() + 0.3D, this.penguin.getZ(), 14, 0.3D, 0.1D, 0.3D, 0.1D);
			}
		}

		@Override
		public void tick() {
			this.ticks++;
		}

		@Override
		public void stop() {
			this.penguin.setPoseState(PenguinEntity.STATE_NORMAL);
		}
	}

	/** Стая: пингвин тянется к ближайшему сородичу, если слишком далеко от своих. */
	public static class FlockGoal extends Goal {
		private final PenguinEntity penguin;
		private PenguinEntity leader;
		private int repath;

		public FlockGoal(PenguinEntity penguin) {
			this.penguin = penguin;
			this.setFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			if (this.penguin.getPoseState() != PenguinEntity.STATE_NORMAL || this.penguin.getRandom().nextInt(40) != 0)
				return false;
			List<PenguinEntity> others = this.penguin.level().getEntitiesOfClass(PenguinEntity.class, this.penguin.getBoundingBox().inflate(24.0D), p -> p != this.penguin);
			PenguinEntity nearest = null;
			double best = Double.MAX_VALUE;
			for (PenguinEntity other : others) {
				double d = this.penguin.distanceToSqr(other);
				if (d < best) {
					best = d;
					nearest = other;
				}
			}
			if (nearest != null && best > 6.0D * 6.0D) {
				this.leader = nearest;
				return true;
			}
			return false;
		}

		@Override
		public boolean canContinueToUse() {
			if (this.leader == null || !this.leader.isAlive())
				return false;
			double d = this.penguin.distanceToSqr(this.leader);
			return d > 3.0D * 3.0D && d < 30.0D * 30.0D;
		}

		@Override
		public void tick() {
			if (--this.repath <= 0) {
				this.repath = 10;
				this.penguin.getNavigation().moveTo(this.leader, 1.0D);
			}
		}

		@Override
		public void stop() {
			this.leader = null;
			this.penguin.getNavigation().stop();
		}
	}

	/** Плывёт к лодке с гребцом и держится рядом (там же ускоряет её — см. PenguinEntity.tick). */
	public static class FollowBoatGoal extends Goal {
		private final PenguinEntity penguin;
		private Entity boat;
		private int repath;

		public FollowBoatGoal(PenguinEntity penguin) {
			this.penguin = penguin;
			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			if (!this.penguin.isInWater() || this.penguin.isBaby() || this.penguin.getRandom().nextInt(10) != 0)
				return false;
			List<Entity> boats = this.penguin.level().getEntities(this.penguin, this.penguin.getBoundingBox().inflate(16.0D), PenguinEntity::isRiddenBoat);
			Entity nearest = null;
			double best = Double.MAX_VALUE;
			for (Entity e : boats) {
				double d = this.penguin.distanceToSqr(e);
				if (d < best) {
					best = d;
					nearest = e;
				}
			}
			if (nearest != null && best > 3.0D * 3.0D) {
				this.boat = nearest;
				return true;
			}
			return false;
		}

		@Override
		public boolean canContinueToUse() {
			return this.boat != null && this.boat.isAlive() && PenguinEntity.isRiddenBoat(this.boat) && this.penguin.isInWater() && this.penguin.distanceToSqr(this.boat) < 20.0D * 20.0D;
		}

		@Override
		public void tick() {
			this.penguin.getLookControl().setLookAt(this.boat, 30.0F, 30.0F);
			if (--this.repath <= 0) {
				this.repath = 8;
				if (this.penguin.distanceToSqr(this.boat) > 2.5D * 2.5D) {
					this.penguin.getNavigation().moveTo(this.boat, 1.6D);
				} else {
					this.penguin.getNavigation().stop();
				}
			}
		}

		@Override
		public void stop() {
			this.boat = null;
			this.penguin.getNavigation().stop();
		}
	}
}