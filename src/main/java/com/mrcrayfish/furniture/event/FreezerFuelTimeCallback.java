package com.mrcrayfish.furniture.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.item.ItemStack;

/**
 * Asks how many ticks an item keeps a freezer cold. The first answer above zero counts.
 */
@FunctionalInterface
public interface FreezerFuelTimeCallback
{
    Event<FreezerFuelTimeCallback> EVENT = EventFactory.createArrayBacked(FreezerFuelTimeCallback.class, listeners -> stack -> {
        for(FreezerFuelTimeCallback listener : listeners)
        {
            int fuelTime = listener.getFuelTime(stack);
            if(fuelTime > 0)
            {
                return fuelTime;
            }
        }
        return 0;
    });

    int getFuelTime(ItemStack stack);
}
