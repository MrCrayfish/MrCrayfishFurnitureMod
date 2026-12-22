package com.mrcrayfish.furniture.util;

import net.minecraft.core.NonNullList;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class ItemStackHelper
{
    public static void saveAllItems(String key, ValueOutput output, NonNullList<ItemStack> list)
    {
        ValueOutput.TypedOutputList<ItemStackWithSlot> items = output.list(key, ItemStackWithSlot.CODEC);
        for(int i = 0; i < list.size(); i++)
        {
            ItemStack stack = list.get(i);
            if(!stack.isEmpty())
            {
                items.add(new ItemStackWithSlot(i, stack));
            }
        }
    }

    public static void loadAllItems(String key, ValueInput input, NonNullList<ItemStack> list)
    {
        list.clear();
        for(ItemStackWithSlot item : input.listOrEmpty(key, ItemStackWithSlot.CODEC))
        {
            if(item.isValidInContainer(list.size()))
            {
                list.set(item.slot(), item.stack());
            }
        }
    }
}
