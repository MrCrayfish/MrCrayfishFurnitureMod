package com.mrcrayfish.furniture.test;

import com.mrcrayfish.furniture.Reference;
import com.mrcrayfish.furniture.block.FurnitureHorizontalBlock;
import com.mrcrayfish.furniture.common.mail.MailBox;
import com.mrcrayfish.furniture.common.mail.PostOffice;
import com.mrcrayfish.furniture.core.ModBlocks;
import com.mrcrayfish.furniture.core.ModItems;
import com.mrcrayfish.furniture.entity.SeatEntity;
import com.mrcrayfish.furniture.item.TrampolineItem;
import com.mrcrayfish.furniture.network.message.C2SMessageLockCrate;
import com.mrcrayfish.furniture.network.message.C2SMessageSendMail;
import com.mrcrayfish.furniture.tileentity.CrateBlockEntity;
import com.mrcrayfish.furniture.tileentity.DoorMatBlockEntity;
import com.mrcrayfish.furniture.tileentity.FreezerBlockEntity;
import com.mrcrayfish.furniture.tileentity.GrillBlockEntity;
import com.mrcrayfish.furniture.tileentity.KitchenSinkBlockEntity;
import com.mrcrayfish.furniture.tileentity.MailBoxBlockEntity;
import com.mrcrayfish.furniture.tileentity.TrampolineBlockEntity;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Function;

/**
 * Uses the furniture the way a player does, and takes a picture of all of it.
 */
public class FurnitureTest implements FabricClientGameTest
{
    private static final BlockPos SPOT = new BlockPos(4, -60, 4);

    @Override
    public void runTest(ClientGameTestContext context)
    {
        try(TestSingleplayerContext world = context.worldBuilder().create())
        {
            TestServerContext server = world.getServer();
            server.runCommand("gamemode survival @a");
            server.runCommand("time set noon");
            this.data(server);
            this.seat(context, server);
            this.trampoline(context, server);
            this.divingBoard(context, server);
            this.grill(context, server);
            this.sink(context, server);
            this.storage(context, server);
            this.mail(context, server);
            this.doorMat(context, server);
            this.creativeTab(context, server);
            this.gallery(context, server);
        }
    }

    private void data(TestServerContext server)
    {
        server.runOnServer(s -> {
            for(Block block : ours(BuiltInRegistries.BLOCK.stream().toList()))
            {
                boolean hasDrops = block.getLootTable().map(key -> s.reloadableRegistries().getLootTable(key).getRandomItems(
                        new net.minecraft.world.level.storage.loot.LootParams.Builder(s.overworld())
                                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_STATE, block.defaultBlockState())
                                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, Vec3.ZERO)
                                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.TOOL, ItemStack.EMPTY)
                                .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.BLOCK)).isEmpty()).map(empty -> !empty).orElse(false);
                check(hasDrops, block + " drops nothing");
            }
            long recipes = s.getRecipeManager().getRecipes().stream().filter(recipe -> recipe.id().identifier().getNamespace().equals(Reference.MOD_ID)).count();
            check(recipes == 524, recipes + " recipes");
            check(s.getRecipeManager().getRecipes().stream().filter(recipe -> recipe.value().getClass().getName().startsWith("com.mrcrayfish")).count() == 12, "Grill or freezer recipes are missing");
            check(s.getAdvancements().getAllAdvancements().stream().filter(advancement -> advancement.id().getNamespace().equals(Reference.MOD_ID)).count() >= 524, "Recipe advancements are missing");
        });
    }

    private void seat(ClientGameTestContext context, TestServerContext server)
    {
        use(context, server, ModBlocks.CHAIR_OAK, ItemStack.EMPTY);
        context.waitTicks(5);
        check(ask(server, s -> player(s).getVehicle() instanceof SeatEntity), "The player does not sit on the chair");
        context.takeScreenshot("seat");
        server.runOnServer(s -> player(s).stopRiding());
        context.waitTicks(5);
        check(ask(server, s -> s.overworld().getEntitiesOfClass(SeatEntity.class, new AABB(SPOT).inflate(3)).isEmpty()), "The empty seat stays");
    }

    private void trampoline(ClientGameTestContext context, TestServerContext server)
    {
        clear(server);
        // The more trampolines side by side, the higher the jump
        server.runCommand("fill 3 -60 3 5 -60 5 cfm:trampoline");
        server.runOnServer(s -> {
            s.overworld().removeBlock(SPOT, false);
            ItemStack stack = new ItemStack(ModBlocks.TRAMPOLINE);
            stack.set(net.minecraft.core.component.DataComponents.BLOCK_ENTITY_DATA, TrampolineItem.colorData(DyeColor.RED));
            player(s).setItemInHand(InteractionHand.MAIN_HAND, stack);
            click(s, SPOT.below());
            check(s.overworld().getBlockEntity(SPOT) instanceof TrampolineBlockEntity trampoline && trampoline.getColour() == DyeColor.RED, "The trampoline is not red");
        });
        server.runCommand("tp @a 4.5 -55 4.5 0 90");
        check(bounces(context, "trampoline"), "The trampoline does not throw the player back");
        context.takeScreenshot("trampoline");
        server.runOnServer(s -> {
            ServerLevel level = s.overworld();
            check(((TrampolineBlockEntity) level.getBlockEntity(SPOT)).getCount() == 9, "The trampolines do not count each other");
            check(TrampolineItem.getColor(level.getBlockState(SPOT).getCloneItemStack(level, SPOT, false)) == DyeColor.RED, "The picked trampoline loses its colour");
            level.destroyBlock(SPOT, true);
            List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(SPOT).inflate(2));
            check(drops.size() == 1 && TrampolineItem.getColor(drops.getFirst().getItem()) == DyeColor.RED, "The broken trampoline loses its colour");
            drops.getFirst().discard();
        });
    }

    private void divingBoard(ClientGameTestContext context, TestServerContext server)
    {
        clear(server);
        server.runOnServer(s -> {
            player(s).setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModBlocks.DIVING_BOARD));
            click(s, SPOT.below());
            check(ours(List.of(s.overworld().getBlockState(SPOT).getBlock())).size() == 1, "The diving board is not placed");
        });
        BlockPos head = server.computeOnServer(s -> BlockPos.betweenClosedStream(SPOT.offset(-1, 0, -1), SPOT.offset(1, 0, 1))
                .filter(pos -> !pos.equals(SPOT) && s.overworld().getBlockState(pos).is(ModBlocks.DIVING_BOARD)).map(BlockPos::immutable).findFirst().orElseThrow());
        server.runCommand("tp @a %s.5 -56 %s.5 0 90".formatted(head.getX(), head.getZ()));
        check(bounces(context, "diving board"), "The diving board does not throw the player back");
    }

    private void grill(ClientGameTestContext context, TestServerContext server)
    {
        use(context, server, ModBlocks.GRILL_RED, new ItemStack(Items.COAL));
        server.runOnServer(s -> {
            player(s).setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BEEF));
            click(s, SPOT);
            GrillBlockEntity grill = blockEntity(s, GrillBlockEntity.class);
            check(grill.getFuel().stream().anyMatch(stack -> stack.is(Items.COAL)), "No coal in the grill");
            check(grill.getGrill().stream().anyMatch(stack -> stack.is(Items.BEEF)), "No beef on the grill");
        });
        context.waitTicks(20);
        context.takeScreenshot("grill");
        int first = this.waitForGrill(context, server);
        server.runOnServer(s -> {
            player(s).setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.SPATULA));
            click(s, SPOT);
        });
        context.waitTicks(5);
        context.takeScreenshot("grill-flip");
        context.waitTicks(first + 40);
        server.runOnServer(s -> click(s, SPOT));
        context.waitTicks(20);
        check(ask(server, s -> player(s).getInventory().contains(new ItemStack(Items.COOKED_BEEF)) || s.overworld().getEntitiesOfClass(ItemEntity.class, new AABB(SPOT).inflate(3)).stream().anyMatch(item -> item.getItem().is(Items.COOKED_BEEF))), "The grill cooks no beef");
    }

    /** Waits until the first side is done, which the game shows by the changed meat. */
    private int waitForGrill(ClientGameTestContext context, TestServerContext server)
    {
        for(int ticks = 0; ticks < 1300; ticks += 20)
        {
            context.waitTicks(20);
            if(ask(server, s -> blockEntity(s, GrillBlockEntity.class).getGrill().stream().anyMatch(stack -> stack.is(Items.COOKED_BEEF))))
            {
                return ticks;
            }
            if(ticks >= 640)
            {
                return ticks;
            }
        }
        throw new AssertionError("The grill never cooks");
    }

    private void sink(ClientGameTestContext context, TestServerContext server)
    {
        use(context, server, ModBlocks.KITCHEN_SINK_LIGHT_OAK, new ItemStack(Items.WATER_BUCKET));
        check(ask(server, s -> blockEntity(s, KitchenSinkBlockEntity.class).getTank().amount == KitchenSinkBlockEntity.CAPACITY / 10), "The bucket does not fill the sink");
        check(ask(server, s -> player(s).getMainHandItem().is(Items.BUCKET)), "The bucket stays full");
        server.runCommand("tp @a 4.5 -59 5.6 180 65");
        context.waitTicks(5);
        context.takeScreenshot("sink");
    }

    private void storage(ClientGameTestContext context, TestServerContext server)
    {
        for(Block block : List.of(ModBlocks.CABINET_OAK, ModBlocks.CABINET_STONE, ModBlocks.BEDSIDE_CABINET_OAK, ModBlocks.DESK_CABINET_OAK, ModBlocks.KITCHEN_DRAWER_OAK, ModBlocks.COOLER_RED, ModBlocks.CRATE_OAK, ModBlocks.FRIDGE_LIGHT))
        {
            use(context, server, block, ItemStack.EMPTY);
            context.waitTicks(5);
            check(context.computeOnClient(client -> client.player.containerMenu != client.player.inventoryMenu), block + " does not open");
            context.takeScreenshot("storage-" + BuiltInRegistries.BLOCK.getKey(block).getPath());
            close(context, server);
        }
        use(context, server, ModBlocks.CRATE_OAK, ItemStack.EMPTY);
        context.waitTicks(5);
        context.runOnClient(client -> net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new C2SMessageLockCrate()));
        context.waitTicks(5);
        check(ask(server, s -> blockEntity(s, CrateBlockEntity.class).isOwnerLocked()), "The crate does not lock");
        close(context, server);
        server.runOnServer(s -> {
            blockEntity(s, CrateBlockEntity.class).setItem(0, new ItemStack(Items.DIAMOND, 3));
            s.overworld().destroyBlock(SPOT, true);
        });
        context.waitTicks(2);
        check(ask(server, s -> s.overworld().getEntitiesOfClass(ItemEntity.class, new AABB(SPOT).inflate(3)).stream().anyMatch(item -> item.getItem().is(ModBlocks.CRATE_OAK.asItem()) || item.getItem().is(Items.DIAMOND))), "The broken crate loses its content");

        // Below a fridge is its freezer
        clear(server);
        server.runOnServer(s -> {
            player(s).setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModBlocks.FRIDGE_LIGHT));
            click(s, SPOT.below());
        });
        BlockPos freezer = server.computeOnServer(s -> BlockPos.betweenClosedStream(SPOT, SPOT.above()).filter(pos -> s.overworld().getBlockEntity(pos) instanceof FreezerBlockEntity).map(BlockPos::immutable).findFirst().orElseThrow());
        server.runOnServer(s -> {
            FreezerBlockEntity blockEntity = (FreezerBlockEntity) s.overworld().getBlockEntity(freezer);
            blockEntity.setItem(0, new ItemStack(Items.WATER_BUCKET));
            blockEntity.setItem(1, new ItemStack(Items.ICE, 4));
            player(s).setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        });
        context.waitTicks(3);
        server.runOnServer(s -> click(s, freezer));
        context.waitTicks(60);
        context.takeScreenshot("freezer");
        check(ask(server, s -> ((FreezerBlockEntity) s.overworld().getBlockEntity(freezer)).getFreezerData().get(0) > 0), "The freezer does not run");
        close(context, server);
    }

    private void mail(ClientGameTestContext context, TestServerContext server)
    {
        clear(server);
        server.runOnServer(s -> {
            player(s).setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModBlocks.MAIL_BOX_OAK));
            click(s, SPOT.below());
        });
        context.waitTicks(5);
        List<MailBox> boxes = server.computeOnServer(s -> PostOffice.getMailBoxes(player(s)));
        check(boxes.size() == 1, boxes.size() + " mail boxes");
        server.runOnServer(s -> {
            player(s).setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            click(s, SPOT);
        });
        context.waitTicks(5);
        context.takeScreenshot("mail-box");
        close(context, server);

        BlockPos postBox = SPOT.east(2);
        server.runOnServer(s -> s.overworld().setBlockAndUpdate(postBox, ModBlocks.POST_BOX.defaultBlockState()));
        context.waitTicks(3);
        server.runOnServer(s -> click(s, postBox));
        context.waitTicks(10);
        context.takeScreenshot("post-box");
        server.runOnServer(s -> player(s).containerMenu.getSlot(0).set(new ItemStack(Items.EMERALD, 7)));
        context.waitTicks(2);
        context.runOnClient(client -> net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new C2SMessageSendMail(client.player.getUUID(), boxes.getFirst().getId())));
        context.waitTicks(5);
        close(context, server);
        context.waitTicks(260);
        check(ask(server, s -> java.util.stream.IntStream.range(0, 9).anyMatch(slot -> blockEntity(s, MailBoxBlockEntity.class).getItem(slot).is(Items.EMERALD))), "The mail does not arrive");
        server.runOnServer(s -> s.overworld().removeBlock(postBox, false));
    }

    private void doorMat(ClientGameTestContext context, TestServerContext server)
    {
        clear(server);
        server.runOnServer(s -> s.overworld().setBlockAndUpdate(SPOT, ModBlocks.DOOR_MAT.defaultBlockState()));
        context.waitTicks(5);
        context.runOnClient(client -> com.mrcrayfish.furniture.item.DoorMatItem.messageScreen.accept(client.level, SPOT));
        context.waitTicks(3);
        context.takeScreenshot("door-mat-screen");
        context.setScreen(() -> null);
        server.runOnServer(s -> blockEntity(s, DoorMatBlockEntity.class).setMessage("Welcome home"));
        server.runCommand("tp @a 4.5 -60 5.9 180 60");
        context.waitTicks(10);
        context.takeScreenshot("door-mat");
    }

    private void creativeTab(ClientGameTestContext context, TestServerContext server)
    {
        server.runCommand("gamemode creative @a");
        context.waitTicks(5);
        context.setScreen(() -> new net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen(net.minecraft.client.Minecraft.getInstance().player, net.minecraft.client.Minecraft.getInstance().player.connection.enabledFeatures(), true));
        context.waitTicks(3);
        context.runOnClient(client -> ((net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen) client.gui.screen()).setSelectedTab(BuiltInRegistries.CREATIVE_MODE_TAB.getValue(Reference.id("creative_tab"))));
        context.waitTicks(3);
        context.takeScreenshot("creative-tab");
        context.setScreen(() -> null);
    }

    private void gallery(ClientGameTestContext context, TestServerContext server)
    {
        clear(server);
        server.runCommand("gamemode spectator @a");
        List<Block> blocks = server.computeOnServer(s -> ours(BuiltInRegistries.BLOCK.stream().toList()));
        int width = 17;
        server.runOnServer(s -> {
            for(int j = 0; j < blocks.size(); j++)
            {
                BlockPos pos = new BlockPos(100 + 2 * (j % width), -60, 100 + 2 * (j / width));
                s.overworld().setBlock(pos, blocks.get(j).defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        });
        for(int part = 0; part < 5; part++)
        {
            server.runCommand("tp @a 117 -52 %s 180 55".formatted(100 + 12 * part + 14));
            context.waitTicks(30);
            context.takeScreenshot("gallery-" + part);
        }
    }

    /* -------------------------------------------------------------------- */

    private static boolean bounces(ClientGameTestContext context, String name)
    {
        double lowest = Double.MAX_VALUE;
        for(int ticks = 0; ticks < 80; ticks++)
        {
            context.waitTick();
            double y = context.computeOnClient(client -> client.player.getY());
            lowest = Math.min(lowest, y);
            if(y > lowest + 0.8)
            {
                return true;
            }
        }
        System.out.println(name + ": lowest " + lowest);
        return false;
    }

    private static void close(ClientGameTestContext context, TestServerContext server)
    {
        context.setScreen(() -> null);
        server.runOnServer(s -> player(s).closeContainer());
        context.waitTicks(2);
    }

    private static void clear(TestServerContext server)
    {
        server.runCommand("fill 1 -60 1 8 -55 8 air");
        server.runCommand("kill @e[type=item]");
        server.runCommand("clear @a");
        server.runCommand("tp @a 4.5 -60 7.0 180 45");
    }

    private static void use(ClientGameTestContext context, TestServerContext server, Block block, ItemStack held)
    {
        clear(server);
        server.runOnServer(s -> {
            s.overworld().setBlockAndUpdate(SPOT, block.defaultBlockState());
            player(s).setItemInHand(InteractionHand.MAIN_HAND, held.copy());
        });
        context.waitTicks(3);
        server.runOnServer(s -> click(s, SPOT));
    }

    private static void click(MinecraftServer server, BlockPos pos)
    {
        ServerPlayer player = player(server);
        // Cabinets and drawers only open from the front
        Direction side = player.getMainHandItem().isEmpty() ? server.overworld().getBlockState(pos).getOptionalValue(FurnitureHorizontalBlock.DIRECTION).map(Direction::getOpposite).orElse(Direction.UP) : Direction.UP;
        BlockHitResult hit = new BlockHitResult(Vec3.atLowerCornerWithOffset(pos, 0.3, 1.0, 0.3), side, pos, false);
        player.gameMode.useItemOn(player, server.overworld(), player.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
    }

    private static ServerPlayer player(MinecraftServer server)
    {
        return server.getPlayerList().getPlayers().getFirst();
    }

    private static <T extends BlockEntity> T blockEntity(MinecraftServer server, Class<T> type)
    {
        return type.cast(server.overworld().getBlockEntity(SPOT));
    }

    private static boolean ask(TestServerContext server, Function<MinecraftServer, Boolean> question)
    {
        return server.<Boolean, RuntimeException>computeOnServer(question::apply);
    }

    private static List<Block> ours(List<Block> blocks)
    {
        return blocks.stream().filter(block -> BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(Reference.MOD_ID)).toList();
    }

    private static void check(boolean success, String failure)
    {
        if(!success)
        {
            throw new AssertionError(failure);
        }
    }
}
