package com.gospi.freezery.entity;

import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.common.NeoForgeMod;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;
import net.minecraft.tags.ItemTags;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.core.registries.BuiltInRegistries;

import com.gospi.freezery.init.FreezeryModEntities;

/**
 * Пингвин. Ведёт себя как дельфин: отлично плавает (быстрее в воде), выпрыгивает из воды,
 * плывёт за лодками и ускоряет их, держится стаей. На суше неуклюж: переваливается и падает на живот.
 * Размножается рыбой (любая из тега fishes), детёныш растёт во взрослого.
 */
public class PenguinEntity extends Animal {
	public static final int STATE_NORMAL = 0;
	public static final int STATE_FALLEN = 1;
	public static final int STATE_LEAPING = 2;

	/** Шанс падения: 1 к N за тик, пока идёт по суше (больше число — реже падает). */
	public static final int TRIP_CHANCE = 260;
	/** Шанс прыжка из воды: 1 к N за тик, пока плавает у поверхности. */
	public static final int LEAP_CHANCE = 140;
	/** Ускорение лодки за тик, пока рядом плывёт пингвин, и потолок скорости лодки (блоков/тик). */
	public static final double BOAT_BOOST = 1.025D;
	public static final double BOAT_MAX_SPEED = 0.55D;
	/** Множитель скорости плавания (атрибут neoforge:swim_speed, у обычных мобов 1.0). */
	public static final double SWIM_SPEED = 2.0D;

	private static final EntityDataAccessor<Integer> DATA_STATE = SynchedEntityData.defineId(PenguinEntity.class, EntityDataSerializers.INT);

	// Плавные значения для анимаций (обновляются в tick() на клиенте и сервере)
	public float swimAnim, swimAnimO;
	public float fallAnim, fallAnimO;
	public float leapAnim, leapAnimO;

	public PenguinEntity(EntityType<PenguinEntity> type, Level world) {
		super(type, world);
		xpReward = 0;
		setNoAi(false);
		// Вода для пингвина — обычная дорога. Плывёт по поверхности (FloatGoal), как зомби/жители:
		// обычная навигация по земле строит путь по поверхности воды, а не вглубь, поэтому он не застревает.
		this.setPathfindingMalus(PathType.WATER, 0.0F);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_STATE, STATE_NORMAL);
	}

	public int getPoseState() {
		return this.entityData.get(DATA_STATE);
	}

	public void setPoseState(int state) {
		this.entityData.set(DATA_STATE, state);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PenguinGoals.TripGoal(this));
		this.goalSelector.addGoal(2, new PanicGoal(this, 1.4));
		this.goalSelector.addGoal(3, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(4, new TemptGoal(this, 1.1, stack -> stack.is(ItemTags.FISHES), false));
		this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.1));
		this.goalSelector.addGoal(6, new PenguinGoals.FollowBoatGoal(this));
		this.goalSelector.addGoal(7, new PenguinGoals.LeapGoal(this));
		this.goalSelector.addGoal(8, new PenguinGoals.FlockGoal(this));
		this.goalSelector.addGoal(9, new RandomStrollGoal(this, 1));
		this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Player.class, 6.0F));
		this.goalSelector.addGoal(11, new RandomLookAroundGoal(this));
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(ItemTags.FISHES);
	}

	@Override
	public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
		return FreezeryModEntities.PENGUIN.get().create(level, EntitySpawnReason.BREEDING);
	}

	/** Любая лодка: обычная, с сундуком, плот, лодки из модов (id заканчивается на boat или raft). */
	public static boolean isBoat(Entity entity) {
		String path = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath();
		return path.endsWith("boat") || path.endsWith("raft");
	}

	/** Лодка на воде, в которой кто-то сидит. */
	public static boolean isRiddenBoat(Entity entity) {
		return isBoat(entity) && entity.isInWater() && entity.isVehicle();
	}

	@Override
	public void tick() {
		super.tick();

		this.swimAnimO = this.swimAnim;
		this.fallAnimO = this.fallAnim;
		this.leapAnimO = this.leapAnim;

		Vec3 motion = this.getDeltaMovement();
		double horizontal = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
		int state = this.getPoseState();

		float swimTarget = this.isInWater() && state != STATE_LEAPING ? Mth.clamp((float) (horizontal / 0.05D), 0.0F, 1.0F) : 0.0F;
		this.swimAnim += (swimTarget - this.swimAnim) * 0.15F;
		this.fallAnim += ((state == STATE_FALLEN ? 1.0F : 0.0F) - this.fallAnim) * 0.3F;
		this.leapAnim += ((state == STATE_LEAPING ? 1.0F : 0.0F) - this.leapAnim) * 0.3F;

		// Упавший пингвин лежит на месте
		if (state == STATE_FALLEN && !this.level().isClientSide()) {
			this.setDeltaMovement(0.0D, motion.y, 0.0D);
		}

		if (this.isInWater()) {
			// Отличный пловец: разгоняется в воде
			if (!this.level().isClientSide() && horizontal > 0.01D && horizontal < 0.28D) {
				this.setDeltaMovement(motion.x * 1.08D, motion.y, motion.z * 1.08D);
			}
			// Ускоряет лодку с гребцом. Лодкой управляет клиент игрока, поэтому считаем и на клиенте, и на сервере.
			for (Entity boat : this.level().getEntities(this, this.getBoundingBox().inflate(2.5D), PenguinEntity::isRiddenBoat)) {
				Vec3 bm = boat.getDeltaMovement();
				double speed = Math.sqrt(bm.x * bm.x + bm.z * bm.z);
				if (speed > 0.05D && speed < BOAT_MAX_SPEED) {
					boat.setDeltaMovement(bm.x * BOAT_BOOST, bm.y, bm.z * BOAT_BOOST);
				}
			}
		}
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.generic.hurt"));
	}

	@Override
	public SoundEvent getDeathSound() {
		return BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.generic.death"));
	}

	public static void init(RegisterSpawnPlacementsEvent event) {
		event.register(FreezeryModEntities.PENGUIN.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				(entityType, world, reason, pos, random) -> Mob.checkMobSpawnRules(entityType, world, reason, pos, random), RegisterSpawnPlacementsEvent.Operation.REPLACE);
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.22);
		builder = builder.add(Attributes.MAX_HEALTH, 8);
		builder = builder.add(Attributes.ARMOR, 0);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 0);
		builder = builder.add(Attributes.FOLLOW_RANGE, 16);
		builder = builder.add(Attributes.STEP_HEIGHT, 0.6);
		builder = builder.add(Attributes.WATER_MOVEMENT_EFFICIENCY, 1.0);
		builder = builder.add(Attributes.TEMPT_RANGE, 10.0); // нужен TemptGoal (идти за рыбой)
		builder = builder.add(NeoForgeMod.SWIM_SPEED, SWIM_SPEED); // скорость плавания (NeoForge)
		return builder;
	}
}