package com.mrcrayfish.furniture.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Called when a player takes a solidified item out of a freezer.
 */
@FunctionalInterface
public interface ItemSolidifyCallback
{
    Event<ItemSolidifyCallback> EVENT = EventFactory.createArrayBacked(ItemSolidifyCallback.class, listeners -> (player, stack) -> {
        for(ItemSolidifyCallback listener : listeners)
        {
            listener.onItemSolidified(player, stack);
        }
    });

    void onItemSolidified(Player player, ItemStack stack);
}
