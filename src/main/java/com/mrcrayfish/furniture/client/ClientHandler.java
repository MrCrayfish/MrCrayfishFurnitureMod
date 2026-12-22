package com.mrcrayfish.furniture.client;

import net.minecraft.world.item.ItemStack;
import com.mrcrayfish.furniture.common.ModTags;
import com.mrcrayfish.furniture.core.ModItems;
import com.mrcrayfish.furniture.core.ModCreativeTabs;
import com.mrcrayfish.furniture.Reference;
import com.mrcrayfish.furniture.client.color.TrampolineTint;
import com.mrcrayfish.furniture.client.event.CreativeScreenEvents;
import com.mrcrayfish.furniture.client.gui.screen.DoorMatScreen;
import com.mrcrayfish.furniture.client.gui.screen.inventory.CrateScreen;
import com.mrcrayfish.furniture.client.gui.screen.inventory.FreezerScreen;
import com.mrcrayfish.furniture.client.gui.screen.inventory.MailBoxScreen;
import com.mrcrayfish.furniture.client.gui.screen.inventory.PostBoxScreen;
import com.mrcrayfish.furniture.client.renderer.tileentity.DoorMatBlockEntityRenderer;
import com.mrcrayfish.furniture.client.renderer.tileentity.GrillBlockEntityRenderer;
import com.mrcrayfish.furniture.client.renderer.tileentity.KitchenSinkBlockEntityRenderer;
import com.mrcrayfish.furniture.core.ModBlockEntities;
import com.mrcrayfish.furniture.core.ModBlocks;
import com.mrcrayfish.furniture.core.ModContainers;
import com.mrcrayfish.furniture.core.ModEntities;
import com.mrcrayfish.furniture.item.DoorMatItem;
import com.mrcrayfish.furniture.network.message.S2CMessageFlipGrill;
import com.mrcrayfish.furniture.network.play.ClientPlayHandler;
import com.mrcrayfish.furniture.tileentity.DoorMatBlockEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Author: MrCrayfish
 */
public class ClientHandler implements ClientModInitializer
{
    @Override
    public void onInitializeClient()
    {
        MenuScreens.register(ModContainers.CRATE, CrateScreen::new);
        MenuScreens.register(ModContainers.POST_BOX, PostBoxScreen::new);
        MenuScreens.register(ModContainers.MAIL_BOX, MailBoxScreen::new);
        MenuScreens.register(ModContainers.FREEZER, FreezerScreen::new);
        EntityRenderers.register(ModEntities.SEAT, NoopRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.GRILL, GrillBlockEntityRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.DOOR_MAT, DoorMatBlockEntityRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.KITCHEN_SINK, KitchenSinkBlockEntityRenderer::new);
        registerColors();
        DoorMatItem.messageScreen = ClientHandler::showDoorMatScreen;
        ClientPlayNetworking.registerGlobalReceiver(S2CMessageFlipGrill.TYPE, (message, context) -> ClientPlayHandler.handleFlipGrillMessage(message));
        LevelRenderEvents.BEFORE_BLOCK_OUTLINE.register(ClientEvents::drawCollisionShape);
        CreativeScreenEvents.register(ModCreativeTabs.MAIN, ModItems.all(), () -> List.of(
                new CreativeScreenEvents.TagFilter(ModTags.Items.GENERAL, new ItemStack(ModBlocks.CHAIR_OAK)),
                new CreativeScreenEvents.TagFilter(ModTags.Items.STORAGE, new ItemStack(ModBlocks.CABINET_OAK)),
                new CreativeScreenEvents.TagFilter(ModTags.Items.BEDROOM, new ItemStack(ModBlocks.DESK_OAK)),
                new CreativeScreenEvents.TagFilter(ModTags.Items.OUTDOORS, new ItemStack(ModBlocks.MAIL_BOX_OAK)),
                new CreativeScreenEvents.TagFilter(ModTags.Items.KITCHEN, new ItemStack(ModBlocks.KITCHEN_COUNTER_CYAN)),
                new CreativeScreenEvents.TagFilter(ModTags.Items.ITEMS, new ItemStack(ModItems.SPATULA))));
    }

    private static void showDoorMatScreen(Level level, BlockPos pos)
    {
        if(level.getBlockEntity(pos) instanceof DoorMatBlockEntity blockEntity)
        {
            Minecraft.getInstance().gui.setScreen(new DoorMatScreen(blockEntity));
        }
    }

    /** Models paint the parts in the shade with the second tint. */
    private static List<BlockTintSource> shaded(int color)
    {
        return List.of(BlockTintSources.constant(0xFFFFFFFF), BlockTintSources.constant(color));
    }

    private static void registerColors()
    {
        BlockColorRegistry.register(shaded(0xFFCCCCCC),
                ModBlocks.PICKET_FENCE_WHITE,
                ModBlocks.PICKET_FENCE_ORANGE,
                ModBlocks.PICKET_FENCE_MAGENTA,
                ModBlocks.PICKET_FENCE_LIGHT_BLUE,
                ModBlocks.PICKET_FENCE_YELLOW,
                ModBlocks.PICKET_FENCE_LIME,
                ModBlocks.PICKET_FENCE_PINK,
                ModBlocks.PICKET_FENCE_GRAY,
                ModBlocks.PICKET_FENCE_LIGHT_GRAY,
                ModBlocks.PICKET_FENCE_CYAN,
                ModBlocks.PICKET_FENCE_PURPLE,
                ModBlocks.PICKET_FENCE_BLUE,
                ModBlocks.PICKET_FENCE_BROWN,
                ModBlocks.PICKET_FENCE_GREEN,
                ModBlocks.PICKET_FENCE_RED,
                ModBlocks.PICKET_FENCE_BLACK,
                ModBlocks.PICKET_GATE_WHITE,
                ModBlocks.PICKET_GATE_ORANGE,
                ModBlocks.PICKET_GATE_MAGENTA,
                ModBlocks.PICKET_GATE_LIGHT_BLUE,
                ModBlocks.PICKET_GATE_YELLOW,
                ModBlocks.PICKET_GATE_LIME,
                ModBlocks.PICKET_GATE_PINK,
                ModBlocks.PICKET_GATE_GRAY,
                ModBlocks.PICKET_GATE_LIGHT_GRAY,
                ModBlocks.PICKET_GATE_CYAN,
                ModBlocks.PICKET_GATE_PURPLE,
                ModBlocks.PICKET_GATE_BLUE,
                ModBlocks.PICKET_GATE_BROWN,
                ModBlocks.PICKET_GATE_GREEN,
                ModBlocks.PICKET_GATE_RED,
                ModBlocks.PICKET_GATE_BLACK,
                ModBlocks.POST_BOX);
        BlockColorRegistry.register(shaded(0xFFBBBBBB),
                ModBlocks.CRATE_STRIPPED_OAK,
                ModBlocks.CRATE_STRIPPED_SPRUCE,
                ModBlocks.CRATE_STRIPPED_BIRCH,
                ModBlocks.CRATE_STRIPPED_JUNGLE,
                ModBlocks.CRATE_STRIPPED_ACACIA,
                ModBlocks.CRATE_STRIPPED_DARK_OAK,
                ModBlocks.CRATE_STRIPPED_CRIMSON,
                ModBlocks.CRATE_STRIPPED_WARPED,
                ModBlocks.CRATE_STRIPPED_MANGROVE,
                ModBlocks.KITCHEN_COUNTER_STRIPPED_OAK,
                ModBlocks.KITCHEN_COUNTER_STRIPPED_SPRUCE,
                ModBlocks.KITCHEN_COUNTER_STRIPPED_BIRCH,
                ModBlocks.KITCHEN_COUNTER_STRIPPED_JUNGLE,
                ModBlocks.KITCHEN_COUNTER_STRIPPED_ACACIA,
                ModBlocks.KITCHEN_COUNTER_STRIPPED_DARK_OAK,
                ModBlocks.KITCHEN_COUNTER_STRIPPED_CRIMSON,
                ModBlocks.KITCHEN_COUNTER_STRIPPED_WARPED,
                ModBlocks.KITCHEN_COUNTER_STRIPPED_MANGROVE,
                ModBlocks.KITCHEN_DRAWER_STRIPPED_OAK,
                ModBlocks.KITCHEN_DRAWER_STRIPPED_SPRUCE,
                ModBlocks.KITCHEN_DRAWER_STRIPPED_BIRCH,
                ModBlocks.KITCHEN_DRAWER_STRIPPED_JUNGLE,
                ModBlocks.KITCHEN_DRAWER_STRIPPED_ACACIA,
                ModBlocks.KITCHEN_DRAWER_STRIPPED_DARK_OAK,
                ModBlocks.KITCHEN_DRAWER_STRIPPED_CRIMSON,
                ModBlocks.KITCHEN_DRAWER_STRIPPED_WARPED,
                ModBlocks.KITCHEN_DRAWER_STRIPPED_MANGROVE,
                ModBlocks.KITCHEN_SINK_LIGHT_STRIPPED_OAK,
                ModBlocks.KITCHEN_SINK_LIGHT_STRIPPED_SPRUCE,
                ModBlocks.KITCHEN_SINK_LIGHT_STRIPPED_BIRCH,
                ModBlocks.KITCHEN_SINK_LIGHT_STRIPPED_JUNGLE,
                ModBlocks.KITCHEN_SINK_LIGHT_STRIPPED_ACACIA,
                ModBlocks.KITCHEN_SINK_LIGHT_STRIPPED_DARK_OAK,
                ModBlocks.KITCHEN_SINK_LIGHT_STRIPPED_CRIMSON,
                ModBlocks.KITCHEN_SINK_LIGHT_STRIPPED_WARPED,
                ModBlocks.KITCHEN_SINK_LIGHT_STRIPPED_MANGROVE,
                ModBlocks.KITCHEN_SINK_DARK_STRIPPED_OAK,
                ModBlocks.KITCHEN_SINK_DARK_STRIPPED_SPRUCE,
                ModBlocks.KITCHEN_SINK_DARK_STRIPPED_BIRCH,
                ModBlocks.KITCHEN_SINK_DARK_STRIPPED_JUNGLE,
                ModBlocks.KITCHEN_SINK_DARK_STRIPPED_ACACIA,
                ModBlocks.KITCHEN_SINK_DARK_STRIPPED_DARK_OAK,
                ModBlocks.KITCHEN_SINK_DARK_STRIPPED_CRIMSON,
                ModBlocks.KITCHEN_SINK_DARK_STRIPPED_WARPED,
                ModBlocks.KITCHEN_SINK_DARK_STRIPPED_MANGROVE);
        BlockColorRegistry.register(shaded(0xFF999999),
                ModBlocks.PARK_BENCH_STRIPPED_OAK,
                ModBlocks.PARK_BENCH_STRIPPED_SPRUCE,
                ModBlocks.PARK_BENCH_STRIPPED_BIRCH,
                ModBlocks.PARK_BENCH_STRIPPED_JUNGLE,
                ModBlocks.PARK_BENCH_STRIPPED_ACACIA,
                ModBlocks.PARK_BENCH_STRIPPED_DARK_OAK,
                ModBlocks.PARK_BENCH_STRIPPED_CRIMSON,
                ModBlocks.PARK_BENCH_STRIPPED_WARPED,
                ModBlocks.PARK_BENCH_STRIPPED_MANGROVE);
        BlockColorRegistry.register(shaded(0xFFCCCCCC),
                ModBlocks.FRIDGE_LIGHT,
                ModBlocks.FREEZER_LIGHT,
                ModBlocks.FRIDGE_DARK,
                ModBlocks.FREEZER_DARK);
        BlockColorRegistry.register(List.of(BlockTintSources.constant(0xFF619961)), ModBlocks.HEDGE_SPRUCE);
        BlockColorRegistry.register(List.of(BlockTintSources.constant(0xFF80A755)), ModBlocks.HEDGE_BIRCH);
        BlockColorRegistry.register(List.of(BlockTintSources.constant(FoliageColor.FOLIAGE_MANGROVE)), ModBlocks.HEDGE_MANGROVE);
        BlockColorRegistry.register(List.of(BlockTintSources.foliage()), ModBlocks.HEDGE_OAK, ModBlocks.HEDGE_JUNGLE, ModBlocks.HEDGE_ACACIA, ModBlocks.HEDGE_DARK_OAK);
        // The old handler ignored the tint index: every tinted part of a trampoline has its colour
        BlockColorRegistry.register(List.of(TrampolineTint.BLOCK, TrampolineTint.BLOCK), ModBlocks.TRAMPOLINE);
        ItemTintSources.ID_MAPPER.put(Reference.id("trampoline"), TrampolineTint.MAP_CODEC);
    }
}
