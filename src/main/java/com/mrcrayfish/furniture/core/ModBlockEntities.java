package com.mrcrayfish.furniture.core;

import com.mrcrayfish.furniture.block.MailBoxBlock;
import com.mrcrayfish.furniture.block.KitchenDrawerBlock;
import com.mrcrayfish.furniture.block.FreezerBlock;
import com.mrcrayfish.furniture.block.TrampolineBlock;
import com.mrcrayfish.furniture.block.KitchenSinkBlock;
import com.mrcrayfish.furniture.block.CrateBlock;
import com.mrcrayfish.furniture.block.DoorMatBlock;
import com.mrcrayfish.furniture.block.BedsideCabinetBlock;
import com.mrcrayfish.furniture.block.GrillBlock;
import com.mrcrayfish.furniture.block.DeskCabinetBlock;
import com.mrcrayfish.furniture.block.CoolerBlock;
import com.mrcrayfish.furniture.block.FridgeBlock;
import com.mrcrayfish.furniture.block.CabinetBlock;
import com.mrcrayfish.furniture.Reference;
import com.mrcrayfish.furniture.tileentity.*;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Author: MrCrayfish
 */
public class ModBlockEntities
{
    public static final BlockEntityType<CabinetBlockEntity> CABINET = register("cabinet", CabinetBlockEntity::new, CabinetBlock.class);
    public static final BlockEntityType<BedsideCabinetBlockEntity> BEDSIDE_CABINET = register("bedside_cabinet", BedsideCabinetBlockEntity::new, BedsideCabinetBlock.class);
    public static final BlockEntityType<DeskCabinetBlockEntity> DESK_CABINET = register("desk_cabinet", DeskCabinetBlockEntity::new, DeskCabinetBlock.class);
    public static final BlockEntityType<CrateBlockEntity> CRATE = register("crate", CrateBlockEntity::new, CrateBlock.class);
    public static final BlockEntityType<MailBoxBlockEntity> MAIL_BOX = register("mail_box", MailBoxBlockEntity::new, MailBoxBlock.class);
    public static final BlockEntityType<TrampolineBlockEntity> TRAMPOLINE = register("trampoline", TrampolineBlockEntity::new, TrampolineBlock.class);
    public static final BlockEntityType<CoolerBlockEntity> COOLER = register("cooler", CoolerBlockEntity::new, CoolerBlock.class);
    public static final BlockEntityType<GrillBlockEntity> GRILL = register("grill", GrillBlockEntity::new, GrillBlock.class);
    public static final BlockEntityType<DoorMatBlockEntity> DOOR_MAT = register("door_mat", DoorMatBlockEntity::new, DoorMatBlock.class);
    public static final BlockEntityType<KitchenDrawerBlockEntity> KITCHEN_DRAWER = register("kitchen_drawer", KitchenDrawerBlockEntity::new, KitchenDrawerBlock.class);
    public static final BlockEntityType<KitchenSinkBlockEntity> KITCHEN_SINK = register("kitchen_sink", KitchenSinkBlockEntity::new, KitchenSinkBlock.class);
    public static final BlockEntityType<FridgeBlockEntity> FRIDGE = register("fridge", FridgeBlockEntity::new, FridgeBlock.class);
    public static final BlockEntityType<FreezerBlockEntity> FREEZER = register("freezer", FreezerBlockEntity::new, FreezerBlock.class);

    public static void init() {}

    /** Every block of the given class has the block entity. */
    private static <T extends BlockEntity> BlockEntityType<T> register(String name, FabricBlockEntityTypeBuilder.Factory<T> factory, Class<? extends Block> type)
    {
        Block[] blocks = BuiltInRegistries.BLOCK.stream().filter(type::isInstance).toArray(Block[]::new);
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Reference.id(name), FabricBlockEntityTypeBuilder.<T>create(factory, blocks).build());
    }
}
