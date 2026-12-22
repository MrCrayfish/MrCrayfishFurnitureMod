package com.mrcrayfish.furniture.core;

import com.mrcrayfish.furniture.Reference;
import com.mrcrayfish.furniture.client.MailBoxEntry;
import com.mrcrayfish.furniture.inventory.container.CrateMenu;
import com.mrcrayfish.furniture.inventory.container.FreezerMenu;
import com.mrcrayfish.furniture.inventory.container.MailBoxMenu;
import com.mrcrayfish.furniture.inventory.container.PostBoxMenu;
import com.mrcrayfish.furniture.tileentity.CrateBlockEntity;
import com.mrcrayfish.furniture.tileentity.FreezerBlockEntity;
import com.mrcrayfish.furniture.tileentity.MailBoxBlockEntity;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

import java.util.List;

/**
 * Author: MrCrayfish
 */
public class ModContainers
{
    public static final MenuType<CrateMenu> CRATE = register("crate", (windowId, inventory, pos) -> {
        CrateBlockEntity crate = (CrateBlockEntity) inventory.player.level().getBlockEntity(pos);
        return new CrateMenu(windowId, inventory, crate, crate.isOwnerLocked());
    }, BlockPos.STREAM_CODEC.cast());
    public static final MenuType<PostBoxMenu> POST_BOX = register("post_box", PostBoxMenu::new, MailBoxEntry.STREAM_CODEC.<RegistryFriendlyByteBuf>cast().apply(ByteBufCodecs.list()));
    public static final MenuType<MailBoxMenu> MAIL_BOX = register("mail_box", (windowId, inventory, pos) ->
            new MailBoxMenu(windowId, inventory, (MailBoxBlockEntity) inventory.player.level().getBlockEntity(pos)), BlockPos.STREAM_CODEC.cast());
    public static final MenuType<FreezerMenu> FREEZER = register("freezer", (windowId, inventory, pos) ->
            new FreezerMenu(windowId, inventory, (FreezerBlockEntity) inventory.player.level().getBlockEntity(pos)), BlockPos.STREAM_CODEC.cast());

    public static void init() {}

    private static <T extends AbstractContainerMenu, D> MenuType<T> register(String name, ExtendedMenuType.ExtendedFactory<T, D> factory, StreamCodec<? super RegistryFriendlyByteBuf, D> codec)
    {
        return Registry.register(BuiltInRegistries.MENU, Reference.id(name), new ExtendedMenuType<>(factory, codec));
    }
}
