package com.mrcrayfish.furniture.tileentity;

import com.mrcrayfish.furniture.item.TrampolineItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.mrcrayfish.furniture.core.ModBlockEntities;
import com.mrcrayfish.furniture.util.BlockEntityUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import org.jspecify.annotations.Nullable;
import java.util.HashSet;
import java.util.Set;

/**
 * Author: MrCrayfish
 */
public class TrampolineBlockEntity extends BlockEntity
{
    private int count = 1;
    private DyeColor colour = DyeColor.WHITE;

    public TrampolineBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.TRAMPOLINE, pos, state);
    }

    protected TrampolineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state)
    {
        super(type, pos, state);
    }

    public void setCount(int count)
    {
        this.count = count;
        BlockEntityUtil.sendUpdatePacket(this);
    }

    public int getCount()
    {
        return this.count;
    }

    public DyeColor getColour()
    {
        return this.colour;
    }

    public void setColour(DyeColor colour)
    {
        this.colour = colour;
        BlockEntityUtil.sendUpdatePacket(this);
    }

    public void updateCount()
    {
        Set<TrampolineBlockEntity> trampolines = new HashSet<>();
        this.isTrampoline(trampolines, this.worldPosition);
        trampolines.forEach(trampoline -> trampoline.setCount(trampolines.size()));
    }

    private void isTrampoline(Set<TrampolineBlockEntity> trampolines, BlockPos pos)
    {
        if(this.level == null)
            return;

        BlockEntity tileEntity = this.level.getBlockEntity(pos);
        if(tileEntity instanceof TrampolineBlockEntity)
        {
            if(trampolines.contains(tileEntity))
                return;

            trampolines.add((TrampolineBlockEntity) tileEntity);
            this.isTrampoline(trampolines, pos.relative(Direction.NORTH));
            this.isTrampoline(trampolines, pos.relative(Direction.EAST));
            this.isTrampoline(trampolines, pos.relative(Direction.SOUTH));
            this.isTrampoline(trampolines, pos.relative(Direction.WEST));
        }
    }

    @Override
    protected void loadAdditional(ValueInput input)
    {
        super.loadAdditional(input);
        DyeColor previous = this.colour;
        this.count = input.getIntOr("Count", 1);
        this.colour = DyeColor.byId(input.getIntOr("Color", DyeColor.WHITE.getId()));
        if(this.colour != previous && this.level != null && this.level.isClientSide())
        {
            // The colour is part of the chunk mesh, which has to be drawn again
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output)
    {
        super.saveAdditional(output);
        output.putInt("Count", this.count);
        output.putInt("Color", this.colour.getId());
    }

    /** A broken or picked trampoline keeps its colour. */
    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components)
    {
        super.collectImplicitComponents(components);
        components.set(DataComponents.BLOCK_ENTITY_DATA, TrampolineItem.colorData(this.colour));
    }

    @Override
    public Object getRenderData()
    {
        return this.colour;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries)
    {
        return this.saveCustomOnly(registries);
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket()
    {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
