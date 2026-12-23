package com.gospi.freezery.entity;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.vehicle.boat.ChestBoat;
import net.minecraft.world.entity.EntityType;

import com.gospi.freezery.init.FreezeryModItems;

public class FirChestBoatEntity extends ChestBoat {
	public FirChestBoatEntity(EntityType<FirChestBoatEntity> type, Level world) {
		super(type, world, FreezeryModItems.FIR_CHEST_BOAT);
	}
}