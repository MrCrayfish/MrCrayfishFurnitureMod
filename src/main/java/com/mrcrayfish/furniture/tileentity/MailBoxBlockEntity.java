package com.mrcrayfish.furniture.tileentity;

import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.minecraft.world.Containers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.UUIDUtil;
import com.mojang.serialization.Codec;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.mrcrayfish.furniture.FurnitureConfig;
import com.mrcrayfish.furniture.common.mail.Mail;
import com.mrcrayfish.furniture.common.mail.PostOffice;
import com.mrcrayfish.furniture.core.ModBlockEntities;
import com.mrcrayfish.furniture.inventory.container.MailBoxMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import org.jspecify.annotations.Nullable;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Author: MrCrayfish
 */
public class MailBoxBlockEntity extends BasicLootBlockEntity implements ExtendedMenuProvider<BlockPos>
{
    private UUID id;
    private String name = "Mail Box";
    private String ownerName;
    private UUID ownerId;

    protected MailBoxBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state)
    {
        super(type, pos, state);
    }

    public MailBoxBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.MAIL_BOX, pos, state);
    }

    public void setId(UUID id)
    {
        if(this.id == null)
        {
            this.id = id;
        }
    }

    @Nullable
    public UUID getId()
    {
        return this.id;
    }

    public void setMailBoxName(String name)
    {
        this.name = name;
    }

    public String getMailBoxName()
    {
        return name;
    }

    public void setOwner(ServerPlayer entity)
    {
        this.ownerId = entity.getUUID();
        this.ownerName = entity.getName().getString();
    }

    @Nullable
    public UUID getOwnerId()
    {
        return this.ownerId;
    }

    @Nullable
    public String getOwnerName()
    {
        return this.ownerName;
    }

    public void setOwnerName(String ownerName)
    {
        this.ownerName = ownerName;
    }

    public void updateOwnerName(ServerPlayer player)
    {
        if(player.getUUID().equals(this.ownerId))
        {
            if(!player.getName().getString().equals(this.ownerName))
            {
                this.ownerName = player.getName().getString();
            }
        }
    }

    public void updateIdAndAttemptClaim(ServerPlayer player)
    {
        if(this.id == null)
        {
            this.id = UUID.randomUUID();
        }
        if(this.ownerId == null)
        {
            this.setOwner(player);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, MailBoxBlockEntity blockEntity)
    {
        MinecraftServer server = level.getServer();
        if(server == null || blockEntity.ownerId == null || blockEntity.id == null)
            return;

        // Attempt to register the mail box if it was somehow removed
        if(!PostOffice.isRegistered(server, blockEntity.ownerId, blockEntity.id))
        {
            ServerPlayer player = server.getPlayerList().getPlayer(blockEntity.ownerId);
            if(player != null)
            {
                PostOffice.registerMailBox(player, blockEntity.id, "Mail Box", blockEntity.worldPosition);
            }
        }
        else if(!blockEntity.isFull() && server.getTickCount() % FurnitureConfig.get().pullMailInterval() == 0)
        {
            Supplier<Mail> supplier = PostOffice.getMailForPlayerMailBox(server, blockEntity.ownerId, blockEntity.id);
            while(!blockEntity.isFull())
            {
                Mail mail = supplier.get();
                if(mail == null) break;
                blockEntity.addItem(mail.stack());
            }
        }
    }

    @Override
    public int getContainerSize()
    {
        return 9;
    }

    @Override
    protected Component getDefaultName()
    {
        return Component.translatable("container.cfm.mail_box", this.ownerName, this.name);
    }

    @Override
    protected AbstractContainerMenu createMenu(int windowId, Inventory playerInventory)
    {
        return new MailBoxMenu(windowId, playerInventory, this);
    }

    @Override
    public BlockPos getScreenOpeningData(ServerPlayer player)
    {
        return this.worldPosition;
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state)
    {
        super.preRemoveSideEffects(pos, state);
        if(this.level instanceof ServerLevel serverLevel && this.id != null && this.ownerId != null)
        {
            /* Drops all items that were queue to be inserted into mail box */
            Supplier<Mail> supplier = PostOffice.getMailForPlayerMailBox(serverLevel.getServer(), this.ownerId, this.id);
            for(Mail mail = supplier.get(); mail != null; mail = supplier.get())
            {
                Containers.dropItemStack(serverLevel, pos.getX(), pos.getY(), pos.getZ(), mail.stack());
            }

            /* Unregisters the mail box */
            PostOffice.unregisterMailBox(serverLevel.getServer(), this.ownerId, this.id);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input)
    {
        super.loadAdditional(input);
        this.id = input.read("MailBoxUUID", UUIDUtil.CODEC).orElse(null);
        this.name = input.getStringOr("MailBoxName", "Mail Box");
        this.ownerName = input.getString("OwnerName").orElse(null);
        this.ownerId = input.read("OwnerUUID", UUIDUtil.CODEC).orElse(null);
    }

    @Override
    protected void saveAdditional(ValueOutput output)
    {
        super.saveAdditional(output);
        output.storeNullable("MailBoxUUID", UUIDUtil.CODEC, this.id);
        output.storeNullable("MailBoxName", Codec.STRING, this.name);
        output.storeNullable("OwnerName", Codec.STRING, this.ownerName);
        output.storeNullable("OwnerUUID", UUIDUtil.CODEC, this.ownerId);
    }

    /** Only what the screen needs; the content stays on the server. */
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries)
    {
        CompoundTag tag = new CompoundTag();
        tag.storeNullable("MailBoxUUID", UUIDUtil.CODEC, this.id);
        tag.storeNullable("MailBoxName", Codec.STRING, this.name);
        tag.storeNullable("OwnerName", Codec.STRING, this.ownerName);
        tag.storeNullable("OwnerUUID", UUIDUtil.CODEC, this.ownerId);
        return tag;
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket()
    {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
