package com.gospi.freezery.entity;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.entity.EntityType;

import com.gospi.freezery.init.FreezeryModItems;

public class FirBoatEntity extends Boat {
	public FirBoatEntity(EntityType<FirBoatEntity> type, Level world) {
		super(type, world, FreezeryModItems.FIR_BOAT);
	}
}