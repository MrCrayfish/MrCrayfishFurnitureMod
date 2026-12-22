package com.mrcrayfish.furniture.item;

import com.mrcrayfish.furniture.Reference;
import com.mrcrayfish.furniture.core.ModBlockEntities;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Author: MrCrayfish
 */
public class TrampolineItem extends BlockItem implements CreativeItem
{
    private static final String COLOR = "Color";

    public TrampolineItem(Block block, Item.Properties properties)
    {
        super(block, properties);
    }

    /** The colour of the trampoline in the stack, or null for a trampoline without one. */
    @Nullable
    public static DyeColor getColor(DataComponentGetter stack)
    {
        TypedEntityData<BlockEntityType<?>> data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        return data != null ? data.copyTagWithoutId().getInt(COLOR).map(DyeColor::byId).orElse(null) : null;
    }

    /** The block entity data of a trampoline of this colour. */
    public static TypedEntityData<BlockEntityType<?>> colorData(DyeColor color)
    {
        CompoundTag data = new CompoundTag();
        data.putInt(COLOR, color.getId());
        return TypedEntityData.of(ModBlockEntities.TRAMPOLINE, data);
    }

    @Override
    public Component getName(ItemStack stack)
    {
        DyeColor color = getColor(stack);
        return color != null ? Component.translatable("block.%s.%s_trampoline".formatted(Reference.MOD_ID, color.getName())) : super.getName(stack);
    }

    @Override
    public void fill(Consumer<ItemStack> output)
    {
        for(DyeColor color : DyeColor.values())
        {
            ItemStack stack = new ItemStack(this);
            stack.set(DataComponents.BLOCK_ENTITY_DATA, colorData(color));
            output.accept(stack);
        }
    }
}
