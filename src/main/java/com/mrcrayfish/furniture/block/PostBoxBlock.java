package com.mrcrayfish.furniture.block;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import com.mrcrayfish.furniture.client.MailBoxEntry;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import com.mrcrayfish.furniture.common.mail.MailBox;
import com.mrcrayfish.furniture.common.mail.PostOffice;
import com.mrcrayfish.furniture.inventory.container.PostBoxMenu;
import com.mrcrayfish.furniture.util.VoxelShapeHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jspecify.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Author: MrCrayfish
 */
public class PostBoxBlock extends FurnitureHorizontalBlock
{
    private static final Component TITLE = Component.translatable("container.cfm.post_box");

    public final VoxelShape SHAPE;

    public PostBoxBlock(Properties properties)
    {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any().setValue(DIRECTION, Direction.NORTH));
        SHAPE = this.generateShape();
    }

    private VoxelShape generateShape()
    {
        List<VoxelShape> shapes = new ArrayList<>();
        shapes.add(Block.box(1, 0, 1, 3, 6, 3));
        shapes.add(Block.box(13, 0, 1, 15, 6, 3));
        shapes.add(Block.box(13, 0, 13, 15, 6, 15));
        shapes.add(Block.box(1, 0, 13, 3, 6, 15));
        shapes.add(Block.box(1, 6, 1, 15, 23, 15));
        return VoxelShapeHelper.combineAll(shapes);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter reader, BlockPos pos, CollisionContext context)
    {
        return SHAPE;
    }

    @Override
    public VoxelShape getOcclusionShape(BlockState state)
    {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult result)
    {
        if(player instanceof ServerPlayer serverPlayer)
        {
            serverPlayer.openMenu(this.getMenuProvider(state, level, pos));
        }
        return InteractionResult.SUCCESS;
    }

    @Nullable
    @Override
    public MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos)
    {
        return new ExtendedMenuProvider<List<MailBoxEntry>>()
        {
            @Override
            public List<MailBoxEntry> getScreenOpeningData(ServerPlayer player)
            {
                // Send the mailbox data when the player opens the post box
                return PostOffice.getMailBoxes(player).stream().map(MailBox::createEntry).toList();
            }

            @Override
            public Component getDisplayName()
            {
                return TITLE;
            }

            @Override
            public AbstractContainerMenu createMenu(int windowId, Inventory playerInventory, Player player)
            {
                return new PostBoxMenu(windowId, playerInventory, ContainerLevelAccess.create(level, pos), List.of());
            }
        };
    }
}
