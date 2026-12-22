package com.mrcrayfish.furniture.util;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Author: MrCrayfish
 */
public class BlockEntityUtil
{
    /**
     * Saves a block entity and sends its update packet to the clients that track it.
     *
     * @param blockEntity the block entity that changed
     */
    public static void sendUpdatePacket(BlockEntity blockEntity)
    {
        if(blockEntity.getLevel() instanceof ServerLevel level)
        {
            blockEntity.setChanged();
            level.getChunkSource().blockChanged(blockEntity.getBlockPos());
        }
    }
}
