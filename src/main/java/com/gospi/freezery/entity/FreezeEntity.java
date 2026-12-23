package com.gospi.freezery.entity;

import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.Difficulty;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.particles.ParticleTypes;

import com.gospi.freezery.init.FreezeryModEntities;

public class FreezeEntity extends Monster {
	/** true, пока Freeze заряжает ледяной шар (синхронизируется на клиент для анимации). */
	private static final EntityDataAccessor<Boolean> DATA_CHARGING = SynchedEntityData.defineId(FreezeEntity.class, EntityDataSerializers.BOOLEAN);

	// Клиентская анимация: плавные значения, обновляются в tick()
	public float chargeAnim, chargeAnimO;
	public float orbitAnim, orbitAnimO;

	public FreezeEntity(EntityType<FreezeEntity> type, Level world) {
		super(type, world);
		xpReward = 0;
		setNoAi(false);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_CHARGING, false);
	}

	public boolean isCharging() {
		return this.entityData.get(DATA_CHARGING);
	}

	public void setCharging(boolean charging) {
		this.entityData.set(DATA_CHARGING, charging);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		// Дальний бой (приоритет выше ближнего): работает на дистанции 3..16, ближе — MeleeAttackGoal
		this.goalSelector.addGoal(0, new IceBallAttackGoal(this));
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2, false) {
			@Override
			protected boolean canPerformAttack(LivingEntity entity) {
				return this.isTimeToAttack() && this.mob.distanceToSqr(entity) < (this.mob.getBbWidth() * this.mob.getBbWidth() + entity.getBbWidth()) && this.mob.getSensing().hasLineOfSight(entity);
			}
		});
		this.goalSelector.addGoal(2, new RandomStrollGoal(this, 1));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
		this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
		this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
		this.goalSelector.addGoal(5, new FloatGoal(this));
	}

	@Override
	public void tick() {
		super.tick();
		this.chargeAnimO = this.chargeAnim;
		this.orbitAnimO = this.orbitAnim;

		// Заряд: быстро нарастает, быстрее спадает после выстрела
		float target = this.isCharging() ? 1.0F : 0.0F;
		this.chargeAnim += (target - this.chargeAnim) * (target > this.chargeAnim ? 0.2F : 0.4F);

		// Скорость вращения кубиков: покой -> ходьба -> зарядка
		Vec3 motion = this.getDeltaMovement();
		float horizontal = (float) Math.min(Math.sqrt(motion.x * motion.x + motion.z * motion.z), 0.3D);
		this.orbitAnim += 0.07F + this.chargeAnim * 0.35F + horizontal * 0.8F;

		// Снежинки вокруг
		if (this.level().isClientSide() && this.random.nextInt(5) == 0) {
			this.level().addParticle(ParticleTypes.SNOWFLAKE, this.getRandomX(0.8D), this.getRandomY(), this.getRandomZ(0.8D), 0.0D, -0.02D, 0.0D);
		}
	}

	/** Сам Freeze не замерзает (ни от эффекта freezing, ни от порошкового снега). */
	@Override
	public boolean canFreeze() {
		return false;
	}

	@Override
	protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
		super.dropCustomDeathLoot(level, source, recentlyHit);
		this.spawnAtLocation(level, new ItemStack(Items.ICE, 1 + this.random.nextInt(3)));
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.generic.hurt"));
	}

	@Override
	public SoundEvent getDeathSound() {
		return BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.generic.death"));
	}

	@Override
	public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason reason) {
		return this.level().dimension() == Level.OVERWORLD ? super.checkSpawnRules(level, reason) : true;
	}

	public static void init(RegisterSpawnPlacementsEvent event) {
		event.register(FreezeryModEntities.FREEZE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (entityType, world, reason, pos, random) -> world.getDifficulty() != Difficulty.PEACEFUL
				&& (EntitySpawnReason.ignoresLightRequirements(reason) || Monster.isDarkEnoughToSpawn(world, pos, random)) && Mob.checkMobSpawnRules(entityType, world, reason, pos, random), RegisterSpawnPlacementsEvent.Operation.REPLACE);
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.3);
		builder = builder.add(Attributes.MAX_HEALTH, 10);
		builder = builder.add(Attributes.ARMOR, 0);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 3);
		builder = builder.add(Attributes.FOLLOW_RANGE, 16);
		builder = builder.add(Attributes.STEP_HEIGHT, 0.6);
		return builder;
	}
}