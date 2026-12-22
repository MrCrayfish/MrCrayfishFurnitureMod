package com.mrcrayfish.furniture.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.function.BiConsumer;

/**
 * Author: MrCrayfish
 */
public class DoorMatItem extends BlockItem
{
    /** Set by the client: opens the screen that asks for the message of a new door mat. */
    public static BiConsumer<Level, BlockPos> messageScreen = (level, pos) -> {};

    public DoorMatItem(Block block, Item.Properties properties)
    {
        super(block, properties);
    }

    @Override
    public InteractionResult place(BlockPlaceContext context)
    {
        InteractionResult result = super.place(context);
        if(result.consumesAction() && context.getLevel().isClientSide())
        {
            messageScreen.accept(context.getLevel(), context.getClickedPos());
        }
        return result;
    }
}
