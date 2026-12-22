package com.mrcrayfish.furniture.client.color;

import com.mojang.serialization.MapCodec;
import com.mrcrayfish.furniture.item.TrampolineItem;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * The colour of a trampoline, which its block entity or its stack knows.
 */
public record TrampolineTint() implements ItemTintSource
{
    public static final MapCodec<TrampolineTint> MAP_CODEC = MapCodec.unit(TrampolineTint::new);

    public static final BlockTintSource BLOCK = new BlockTintSource()
    {
        @Override
        public int color(BlockState state)
        {
            return 0xFFFFFFFF;
        }

        @Override
        public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos)
        {
            return tint(level.getBlockEntityRenderData(pos) instanceof DyeColor color ? color : null);
        }
    };

    @Override
    public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner)
    {
        return tint(TrampolineItem.getColor(stack));
    }

    @Override
    public MapCodec<TrampolineTint> type()
    {
        return MAP_CODEC;
    }

    private static int tint(@Nullable DyeColor color)
    {
        return color != null ? ARGB.opaque(color.getMapColor().col) : 0xFFFFFFFF;
    }
}
