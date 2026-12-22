package com.mrcrayfish.furniture.tileentity;

import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.mrcrayfish.furniture.block.CabinetBlock;
import com.mrcrayfish.furniture.block.CrateBlock;
import com.mrcrayfish.furniture.core.ModBlockEntities;
import com.mrcrayfish.furniture.core.ModSounds;
import com.mrcrayfish.furniture.inventory.container.CrateMenu;
import com.mrcrayfish.furniture.util.BlockEntityUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import org.jspecify.annotations.Nullable;
import java.util.UUID;

/**
 * Author: MrCrayfish
 */
public class CrateBlockEntity extends BasicLootBlockEntity implements ExtendedMenuProvider<BlockPos>
{
    private UUID ownerUuid;
    private boolean locked;

    protected CrateBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state)
    {
        super(type, pos, state);
    }

    public CrateBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.CRATE, pos, state);
    }

    @Override
    public int getContainerSize()
    {
        return 27;
    }

    @Override
    protected Component getDefaultName()
    {
        return Component.translatable("container.cfm.crate");
    }

    @Override
    protected AbstractContainerMenu createMenu(int windowId, Inventory playerInventory)
    {
        if(this.locked && !this.ownerUuid.equals(playerInventory.player.getUUID()))
        {
            sendChestLockedNotifications(Vec3.atCenterOf(this.worldPosition), playerInventory.player, this.getDisplayName());
            return null;
        }
        return new CrateMenu(windowId, playerInventory, this, this.locked);
    }

    @Override
    public boolean isMatchingContainerMenu(AbstractContainerMenu menu)
    {
        return menu instanceof CrateMenu crateMenu && crateMenu.getBlockEntity() == this;
    }

    public UUID getOwner()
    {
        return ownerUuid;
    }

    public void setOwner(UUID uuid)
    {
        this.ownerUuid = uuid;
    }

    public boolean isOwnerLocked()
    {
        return this.locked;
    }

    public void setLocked(boolean locked)
    {
        this.locked = locked;
        BlockEntityUtil.sendUpdatePacket(this);
    }

    @Override
    public void onOpen(Level level, BlockPos pos, BlockState state)
    {
        this.playLidSound(state, ModSounds.BLOCK_CABINET_OPEN);
        this.setLidState(state, true);
    }

    @Override
    public void onClose(Level level, BlockPos pos, BlockState state)
    {
        this.playLidSound(state, ModSounds.BLOCK_CABINET_CLOSE);
        this.setLidState(state, false);
    }

    public void removeUnauthorisedPlayers()
    {
        if(this.locked)
        {
            int x = this.worldPosition.getX();
            int y = this.worldPosition.getY();
            int z = this.worldPosition.getZ();
            for(ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, new AABB((float) x - 5.0F, (float) y - 5.0F, (float) z - 5.0F, (float) (x + 1) + 5.0F, (float) (y + 1) + 5.0F, (float) (z + 1) + 5.0F)))
            {
                if(player.containerMenu instanceof CrateMenu)
                {
                    Container container = ((CrateMenu) player.containerMenu).getBlockEntity();
                    if(this == container && !player.getUUID().equals(this.ownerUuid))
                    {
                        player.closeContainer();
                    }
                }
            }
        }
    }

    private void playLidSound(BlockState state, SoundEvent event)
    {
        Vec3i directionVec = state.getValue(CabinetBlock.DIRECTION).getUnitVec3i();
        double x = this.worldPosition.getX() + 0.5D + directionVec.getX() / 2.0D;
        double y = this.worldPosition.getY() + 0.5D + directionVec.getY() / 2.0D;
        double z = this.worldPosition.getZ() + 0.5D + directionVec.getZ() / 2.0D;
        Level level = this.getLevel();
        if(level != null)
        {
            level.playSound(null, x, y, z, event, SoundSource.BLOCKS, 0.75F, level.getRandom().nextFloat() * 0.1F + 0.7F);
        }
    }

    private void setLidState(BlockState state, boolean open)
    {
        Level level = this.getLevel();
        if(level != null)
        {
            level.setBlock(this.getBlockPos(), state.setValue(CrateBlock.OPEN, open), 3);
        }
    }

    @Override
    public boolean canPlaceItemThroughFace(int i, ItemStack itemStack, @Nullable Direction direction)
    {
        return !locked;
    }

    @Override
    public boolean canTakeItemThroughFace(int i, ItemStack itemStack, Direction direction)
    {
        return !locked;
    }

    @Override
    public BlockPos getScreenOpeningData(ServerPlayer player)
    {
        return this.worldPosition;
    }

    @Override
    protected void loadAdditional(ValueInput input)
    {
        super.loadAdditional(input);
        this.ownerUuid = input.read("OwnerUUID", UUIDUtil.CODEC).orElse(null);
        this.locked = input.getBooleanOr("Locked", false);
    }

    @Override
    protected void saveAdditional(ValueOutput output)
    {
        super.saveAdditional(output);
        output.storeNullable("OwnerUUID", UUIDUtil.CODEC, this.ownerUuid);
        output.putBoolean("Locked", this.locked);
    }

    /** Only what the screen needs; the content stays on the server. */
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries)
    {
        CompoundTag tag = new CompoundTag();
        tag.storeNullable("OwnerUUID", UUIDUtil.CODEC, this.ownerUuid);
        tag.putBoolean("Locked", this.locked);
        return tag;
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket()
    {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
