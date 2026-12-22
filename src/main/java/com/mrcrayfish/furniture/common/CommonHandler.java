package com.mrcrayfish.furniture.common;

import com.mrcrayfish.furniture.block.UpgradedGateBlock;
import com.mrcrayfish.furniture.block.UpgradedFenceBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.pathfinder.PathType;
import net.fabricmc.fabric.api.registry.LandPathTypeRegistry;
import com.mrcrayfish.furniture.core.ModBlockEntities;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import com.mrcrayfish.furniture.core.ModItems;
import com.mrcrayfish.furniture.tileentity.GrillBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Author: MrCrayfish
 */
public class CommonHandler
{
    public static void setup()
    {
        DispenserBlock.registerBehavior(ModItems.SPATULA, (source, stack) ->
        {
            Direction direction = source.state().getValue(DispenserBlock.FACING);
            BlockPos pos = source.pos().relative(direction).below();
            BlockEntity tileEntity = source.level().getBlockEntity(pos);
            if(tileEntity instanceof GrillBlockEntity)
            {
                ((GrillBlockEntity) tileEntity).flipItems();
            }
            return stack;
        });
        for(Block block : BuiltInRegistries.BLOCK)
        {
            if(block instanceof UpgradedFenceBlock)
            {
                LandPathTypeRegistry.register(block, PathType.FENCE, null);
            }
            else if(block instanceof UpgradedGateBlock)
            {
                LandPathTypeRegistry.register(block, (state, neighbor) -> state.getValue(UpgradedGateBlock.OPEN) ? PathType.OPEN : PathType.FENCE);
            }
        }
        FluidStorage.SIDED.registerForBlockEntity((sink, side) -> sink.getTank(), ModBlockEntities.KITCHEN_SINK);
    }
}
