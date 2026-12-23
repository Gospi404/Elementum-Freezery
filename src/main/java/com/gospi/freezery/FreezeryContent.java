package com.gospi.freezery;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.fml.common.Mod;
import net.neoforged.bus.api.IEventBus;

import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.food.FoodProperties;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredBlock;
import com.gospi.freezery.block.BlueberryBushBlock;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;

import com.gospi.freezery.effect.FreezingMobEffect;
import com.gospi.freezery.entity.IceBallProjectile;
import com.gospi.freezery.worldgen.FirTreeFeature;
import com.gospi.freezery.worldgen.BlueberryPatchFeature;

/**
 * Свои регистрации мода (не трогаются MCreator, т.к. это отдельный @Mod-вход с тем же id).
 * Здесь: эффект freezing, зелья, сущность-снаряд ice_ball_projectile и рецепты варки.
 */
@Mod(FreezeryContent.MODID)
public class FreezeryContent {
	public static final String MODID = "freezery";

	public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, MODID);
	public static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(Registries.POTION, MODID);
	public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, MODID);

	public static final DeferredHolder<MobEffect, FreezingMobEffect> FREEZING = EFFECTS.register("freezing", () -> new FreezingMobEffect());

	// 5 секунд и 10 секунд (с редстоуном)
	public static final DeferredHolder<Potion, Potion> FREEZING_POTION = POTIONS.register("freezing", () -> new Potion("freezing", new MobEffectInstance(FREEZING, 100)));
	public static final DeferredHolder<Potion, Potion> LONG_FREEZING_POTION = POTIONS.register("long_freezing", () -> new Potion("freezing", new MobEffectInstance(FREEZING, 200)));

	public static final DeferredHolder<EntityType<?>, EntityType<IceBallProjectile>> ICE_BALL_PROJECTILE = ENTITY_TYPES.register("ice_ball_projectile",
			id -> EntityType.Builder.<IceBallProjectile>of(IceBallProjectile::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build(ResourceKey.create(Registries.ENTITY_TYPE, id)));

	// Деревья: configured_feature в data/freezery/worldgen/configured_feature ссылаются на эти типы
	public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, MODID);
	public static final DeferredHolder<Feature<?>, FirTreeFeature> FIR_TREE = FEATURES.register("fir_tree", () -> new FirTreeFeature(false));
	public static final DeferredHolder<Feature<?>, FirTreeFeature> MEGA_FIR_TREE = FEATURES.register("mega_fir_tree", () -> new FirTreeFeature(true));
	public static final DeferredHolder<Feature<?>, BlueberryPatchFeature> BLUEBERRY_PATCH = FEATURES.register("blueberry_patch", () -> new BlueberryPatchFeature());

	// Голубика: куст, ягода (ставит куст) и пирог
	public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);

	public static final DeferredBlock<BlueberryBushBlock> BLUEBERRY_BUSH = BLOCKS.registerBlock("blueberry_bush",
			props -> new BlueberryBushBlock(props.mapColor(MapColor.PLANT).randomTicks().noCollision().sound(SoundType.SWEET_BERRY_BUSH).pushReaction(PushReaction.DESTROY)));

	public static final DeferredItem<BlockItem> BLUEBERRY = ITEMS.registerItem("blueberry",
			props -> new BlockItem(BLUEBERRY_BUSH.get(), props.food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.1F).build()).useItemDescriptionPrefix()));

	public static final DeferredItem<Item> BLUEBERRY_PIE = ITEMS.registerItem("blueberry_pie",
			props -> new Item(props.food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.3F).build())));

	// Черничное печенье: как обычное (2 сытости), но чуть лучше
	public static final DeferredItem<Item> BLUEBERRY_COOKIE = ITEMS.registerItem("blueberry_cookie",
			props -> new Item(props.food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.2F).build())));

	public FreezeryContent(IEventBus modBus) {
		EFFECTS.register(modBus);
		POTIONS.register(modBus);
		ENTITY_TYPES.register(modBus);
		FEATURES.register(modBus);
		BLOCKS.register(modBus);
		ITEMS.register(modBus);
		NeoForge.EVENT_BUS.addListener(FreezeryContent::onRegisterBrewing);
	}

	private static void onRegisterBrewing(RegisterBrewingRecipesEvent event) {
		Item iceBall = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(MODID, "ice_ball"));
		if (iceBall == Items.AIR)
			return;
		// Awkward Potion + ice_ball -> Freezing; + redstone -> longer Freezing
		event.getBuilder().addMix(Potions.AWKWARD, iceBall, FREEZING_POTION);
		event.getBuilder().addMix(FREEZING_POTION, Items.REDSTONE, LONG_FREEZING_POTION);
		// Взрывчатка (splash) и драконье дыхание (lingering) работают автоматически для всех зелий.
	}
}