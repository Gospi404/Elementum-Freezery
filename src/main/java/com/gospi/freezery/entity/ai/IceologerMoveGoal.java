package com.gospi.freezery.entity.ai;

import java.util.EnumSet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

/** Криомант держит дистанцию: отходит, если цель ближе 6 блоков, и подходит, если дальше 13. */
public class IceologerMoveGoal extends Goal {
	private final PathfinderMob mob;

	public IceologerMoveGoal(PathfinderMob mob) {
		this.mob = mob;
		this.setFlags(EnumSet.of(Flag.MOVE));
	}

	@Override
	public boolean canUse() {
		LivingEntity t = mob.getTarget();
		return t != null && t.isAlive();
	}

	@Override
	public void tick() {
		LivingEntity t = mob.getTarget();
		if (t == null)
			return;
		float d = mob.distanceTo(t);
		if (d < 6.0F) {
			if (mob.getNavigation().isDone()) {
				Vec3 p = DefaultRandomPos.getPosAway(mob, 8, 4, t.position());
				if (p != null)
					mob.getNavigation().moveTo(p.x, p.y, p.z, 1.1);
			}
		} else if (d > 13.0F) {
			mob.getNavigation().moveTo(t, 1.0);
		} else {
			mob.getNavigation().stop();
		}
	}
}