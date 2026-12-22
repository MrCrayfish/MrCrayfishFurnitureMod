package com.mrcrayfish.furniture.mixin.client;

import com.mrcrayfish.furniture.block.BlindsBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Author: MrCrayfish
 */
@Mixin(Block.class)
public class BlockMixin
{
    /** Blinds block the light but let one see the block behind them. */
    @Inject(method = "shouldRenderFace", at = @At("HEAD"), cancellable = true)
    private static void cfm$shouldRenderSideWithBlinds(BlockState state, BlockState neighborState, Direction direction, CallbackInfoReturnable<Boolean> cir)
    {
        if(neighborState.getBlock() instanceof BlindsBlock)
        {
            cir.setReturnValue(true);
        }
    }
}
