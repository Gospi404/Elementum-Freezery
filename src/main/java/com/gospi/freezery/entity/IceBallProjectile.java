package com.gospi.freezery.entity;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.util.Mth;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.particles.ParticleTypes;

import com.gospi.freezery.FreezeryContent;
import com.gospi.freezery.effect.FreezingMobEffect;

/**
 * Ледяной шар. Урон зависит от расстояния, которое он пролетел до цели:
 * вплотную -> MAX_DAMAGE, на FALLOFF_RANGE блоков и дальше -> MIN_DAMAGE.
 * Длительность заморозки масштабируется так же.
 */
public class IceBallProjectile extends ThrowableItemProjectile {
	public static final float MAX_DAMAGE = 7.0F;
	public static final float MIN_DAMAGE = 1.5F;
	public static final float FALLOFF_RANGE = 16.0F;
	public static final float MAX_FLIGHT = 28.0F;
	public static final int MIN_FREEZE_TICKS = 60;
	public static final int MAX_FREEZE_TICKS = 120;

	private Vec3 origin;

	public IceBallProjectile(EntityType<? extends IceBallProjectile> type, Level level) {
		super(type, level);
	}

	public IceBallProjectile(Level level, LivingEntity owner, ItemStack stack) {
		super(FreezeryContent.ICE_BALL_PROJECTILE.get(), owner, level, stack);
	}

	public static Item iceBallItem() {
		return BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(FreezeryContent.MODID, "ice_ball"));
	}

	public static ItemStack defaultStack() {
		return new ItemStack(iceBallItem());
	}

	@Override
	protected Item getDefaultItem() {
		return iceBallItem();
	}

	@Override
	protected double getDefaultGravity() {
		return 0.02D;
	}

	@Override
	public void tick() {
		if (this.origin == null)
			this.origin = this.position();
		super.tick();
		if (this.level().isClientSide()) {
			this.level().addParticle(ParticleTypes.SNOWFLAKE, this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
		} else if (this.position().distanceToSqr(this.origin) > MAX_FLIGHT * MAX_FLIGHT) {
			this.discard();
		}
	}

	@Override
	protected boolean canHitEntity(Entity target) {
		// Фризы друг в друга не попадают
		return !(target instanceof FreezeEntity) && super.canHitEntity(target);
	}

	@Override
	protected void onHitEntity(EntityHitResult result) {
		super.onHitEntity(result);
		if (!(this.level() instanceof ServerLevel serverLevel))
			return;
		Entity target = result.getEntity();

		double distance = this.origin != null ? this.origin.distanceTo(result.getLocation()) : FALLOFF_RANGE;
		float closeness = 1.0F - Mth.clamp((float) (distance / FALLOFF_RANGE), 0.0F, 1.0F); // 1 = вплотную, 0 = далеко
		float damage = Mth.lerp(closeness, MIN_DAMAGE, MAX_DAMAGE);

		target.hurtServer(serverLevel, this.damageSources().thrown(this, this.getOwner()), damage);

		if (target instanceof LivingEntity living && living.isAlive() && !FreezingMobEffect.isImmune(living)) {
			int ticks = Mth.floor(Mth.lerp(closeness, MIN_FREEZE_TICKS, MAX_FREEZE_TICKS));
			living.addEffect(new MobEffectInstance(FreezeryContent.FREEZING, ticks, 0), this.getOwner());
		}
	}

	@Override
	protected void onHit(HitResult result) {
		super.onHit(result);
		if (this.level() instanceof ServerLevel serverLevel) {
			serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY(), this.getZ(), 14, 0.15, 0.15, 0.15, 0.08);
			this.playSound(SoundEvents.GLASS_BREAK, 0.6F, 1.6F);
			this.discard();
		}
	}
}