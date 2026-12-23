package com.gospi.freezery.entity;

import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.*;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.util.Mth;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.EnumSet;
import java.util.List;

import com.gospi.freezery.init.FreezeryModEntities;

/**
 * Сова-дозорный. Ночью летает и бодрствует, днём спит там, где села.
 * Фишка — «Ночной дозор»: если рядом с совой есть игрок и враждебные мобы, она ухает
 * и подсвечивает всех врагов вокруг (эффект Glowing виден сквозь стены).
 * Вторая фишка — «Совиная благодарность»: сырой кролик в руке подзывает сову, а угощение даёт игроку ночное зрение.
 */
public class OwlEntity extends PathfinderMob {
	/** Радиус дозора (блоки), пауза между уханьями и длительность подсветки (тики). */
	public static final int WATCH_RADIUS = 20;
	public static final int WATCH_COOLDOWN = 300;
	public static final int GLOW_TICKS = 160;
	/** Награда за угощение (сырой кролик): ночное зрение (тики) и пауза до следующего угощения. */
	public static final int GIFT_NIGHT_VISION_TICKS = 6000;
	public static final int GIFT_COOLDOWN = 3600;
	private static final int HOOT_TICKS = 24;

	private static final EntityDataAccessor<Boolean> DATA_DOZING = SynchedEntityData.defineId(OwlEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> DATA_HOOTING = SynchedEntityData.defineId(OwlEntity.class, EntityDataSerializers.BOOLEAN);

	// Плавные значения для анимаций (клиент и сервер)
	public float flyAnim, flyAnimO, sleepAnim, sleepAnimO, hootAnim, hootAnimO, flapAnim, flapAnimO;
	private int watchCooldown;
	private int hootTicks;
	private int giftCooldown;

	public OwlEntity(EntityType<OwlEntity> type, Level world) {
		super(type, world);
		xpReward = 0;
		setNoAi(false);
		this.moveControl = new FlyingMoveControl(this, 10, false);
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
		navigation.setCanOpenDoors(false);
		navigation.setCanFloat(true);
		return navigation;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_DOZING, false);
		builder.define(DATA_HOOTING, false);
	}

	public boolean isDozing() {
		return this.entityData.get(DATA_DOZING);
	}

	private void setDozing(boolean dozing) {
		this.entityData.set(DATA_DOZING, dozing);
	}

	public boolean isHooting() {
		return this.entityData.get(DATA_HOOTING);
	}

	private void setHooting(boolean hooting) {
		this.entityData.set(DATA_HOOTING, hooting);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(0, new PanicGoal(this, 1.5));
		this.goalSelector.addGoal(1, new SleepGoal());
		this.goalSelector.addGoal(2, new TemptGoal(this, 1.0, stack -> stack.is(Items.RABBIT), false));
		this.goalSelector.addGoal(3, new WaterAvoidingRandomFlyingGoal(this, 1.0));
		this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
	}

	/** Днём сова, севшая на землю, спит; удар или наступление ночи её будят. */
	private boolean shouldSleep() {
		return this.onGround() && !this.isInWater() && !this.level().isDarkOutside() && this.hurtTime == 0;
	}

	private class SleepGoal extends Goal {
		SleepGoal() {
			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
		}

		@Override
		public boolean canUse() {
			return shouldSleep();
		}

		@Override
		public boolean canContinueToUse() {
			return shouldSleep();
		}

		@Override
		public void start() {
			getNavigation().stop();
			setDozing(true);
		}

		@Override
		public void stop() {
			setDozing(false);
		}
	}

	@Override
	public void tick() {
		super.tick();

		this.flyAnimO = this.flyAnim;
		this.sleepAnimO = this.sleepAnim;
		this.hootAnimO = this.hootAnim;
		this.flapAnimO = this.flapAnim;

		boolean flying = !this.onGround() && !this.isInWater();
		this.flyAnim += ((flying ? 1.0F : 0.0F) - this.flyAnim) * 0.2F;
		this.sleepAnim += ((this.isDozing() ? 1.0F : 0.0F) - this.sleepAnim) * 0.1F;
		this.hootAnim += ((this.isHooting() ? 1.0F : 0.0F) - this.hootAnim) * 0.25F;
		if (flying) {
			this.flapAnim += 0.55F + Math.max(0.0F, (float) this.getDeltaMovement().y) * 1.2F; // в подъёме машет чаще
		}

		if (!this.level().isClientSide()) {
			if (this.giftCooldown > 0) {
				this.giftCooldown--;
			}
			this.watch();
		}
	}

	/** Ночной дозор: враги рядом с игроком -> уханье и подсветка. */
	private void watch() {
		if (this.hootTicks > 0 && --this.hootTicks == 0) {
			this.setHooting(false);
		}
		if (this.watchCooldown > 0) {
			this.watchCooldown--;
			return;
		}
		if (this.tickCount % 20 != 0 || this.isDozing() || !this.level().isDarkOutside() || this.level().getNearestPlayer(this, 24.0D) == null) {
			return;
		}
		List<Monster> monsters = this.level().getEntitiesOfClass(Monster.class, this.getBoundingBox().inflate(WATCH_RADIUS), Monster::isAlive);
		if (monsters.isEmpty()) {
			return;
		}
		for (Monster monster : monsters) {
			monster.addEffect(new MobEffectInstance(MobEffects.GLOWING, GLOW_TICKS, 0, false, false));
		}
		this.watchCooldown = WATCH_COOLDOWN;
		this.hoot();
	}

	/** Уханье: анимация «раздувания» и звук. */
	private void hoot() {
		this.setHooting(true);
		this.hootTicks = HOOT_TICKS;
		this.playSound(BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.parrot.ambient")), 1.4F, 0.5F);
	}

	/** Совиная благодарность: угощение сырым кроликом -> ночное зрение игроку. */
	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!stack.is(Items.RABBIT) || this.giftCooldown > 0) {
			return super.mobInteract(player, hand);
		}
		if (this.level() instanceof ServerLevel serverLevel) {
			stack.consume(1, player);
			player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, GIFT_NIGHT_VISION_TICKS, 0, true, true));
			this.giftCooldown = GIFT_COOLDOWN;
			this.hoot();
			serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getEyeY(), this.getZ(), 7, 0.3D, 0.3D, 0.3D, 0.0D);
		}
		return InteractionResult.SUCCESS;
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
		event.register(FreezeryModEntities.OWL.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				(entityType, world, reason, pos, random) -> Mob.checkMobSpawnRules(entityType, world, reason, pos, random), RegisterSpawnPlacementsEvent.Operation.REPLACE);
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.2);
		builder = builder.add(Attributes.FLYING_SPEED, 0.5);
		builder = builder.add(Attributes.MAX_HEALTH, 7);
		builder = builder.add(Attributes.ARMOR, 0);
		builder = builder.add(Attributes.FOLLOW_RANGE, 16);
		builder = builder.add(Attributes.STEP_HEIGHT, 0.6);
		builder = builder.add(Attributes.SAFE_FALL_DISTANCE, 1024); // мягко садится с любой высоты
		builder = builder.add(Attributes.TEMPT_RANGE, 10.0); // нужен TemptGoal (подлетает к кролику в руке)
		return builder;
	}
}