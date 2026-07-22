package com.cruzer.simpleboats.item;

import java.util.function.Supplier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;

public class SailboatItem extends AbstractPoweredBoatItem
{
    public SailboatItem(Supplier<? extends EntityType<? extends AbstractBoat>> typeSupplier, Properties settings) {
        super(typeSupplier, settings);
    }
}
