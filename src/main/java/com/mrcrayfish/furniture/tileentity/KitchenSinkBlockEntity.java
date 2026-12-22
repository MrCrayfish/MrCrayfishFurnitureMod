package com.mrcrayfish.furniture.tileentity;

import net.minecraft.world.level.block.entity.BlockEntityType;
import com.mrcrayfish.furniture.core.ModBlockEntities;
import com.mrcrayfish.furniture.util.BlockEntityUtil;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * Author: MrCrayfish
 */
public class KitchenSinkBlockEntity extends BlockEntity
{
    public static final long CAPACITY = FluidConstants.BUCKET * 10;
    private static final long DROPLETS_PER_MILLIBUCKET = FluidConstants.BUCKET / 1000;

    private final SingleFluidStorage tank = SingleFluidStorage.withFixedCapacity(CAPACITY, () -> BlockEntityUtil.sendUpdatePacket(this));

    public KitchenSinkBlockEntity(BlockPos pos, BlockState state)
    {
        this(ModBlockEntities.KITCHEN_SINK, pos, state);
    }

    protected KitchenSinkBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state)
    {
        super(type, pos, state);
    }

    public SingleFluidStorage getTank()
    {
        return this.tank;
    }

    /** Takes up to the given amount out of the sink and tells how much that was. */
    public long drain(long amount)
    {
        try(Transaction transaction = Transaction.openOuter())
        {
            long drained = this.tank.isResourceBlank() ? 0 : this.tank.extract(this.tank.getResource(), amount, transaction);
            transaction.commit();
            return drained;
        }
    }

    /** Pours up to the given amount into the sink and tells how much fitted. */
    public long fill(Fluid fluid, long amount)
    {
        try(Transaction transaction = Transaction.openOuter())
        {
            long filled = this.tank.insert(FluidVariant.of(fluid), amount, transaction);
            transaction.commit();
            return filled;
        }
    }

    @Override
    protected void loadAdditional(ValueInput input)
    {
        super.loadAdditional(input);
        Fluid fluid = input.read("FluidName", BuiltInRegistries.FLUID.byNameCodec()).orElse(Fluids.EMPTY);
        // Sinks of the Forge versions counted in millibuckets
        long amount = input.getLong("Droplets").orElseGet(() -> input.getIntOr("Amount", 0) * DROPLETS_PER_MILLIBUCKET);
        this.tank.variant = FluidVariant.of(fluid);
        this.tank.amount = fluid == Fluids.EMPTY ? 0 : Math.clamp(amount, 0, CAPACITY);
    }

    @Override
    protected void saveAdditional(ValueOutput output)
    {
        super.saveAdditional(output);
        output.store("FluidName", BuiltInRegistries.FLUID.byNameCodec(), this.tank.variant.getFluid());
        output.putLong("Droplets", this.tank.amount);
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
