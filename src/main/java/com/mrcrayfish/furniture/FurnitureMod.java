package com.mrcrayfish.furniture;

import com.mrcrayfish.furniture.common.CommonHandler;
import com.mrcrayfish.furniture.common.mail.PostOffice;
import com.mrcrayfish.furniture.core.*;
import com.mrcrayfish.furniture.network.PacketHandler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Author: MrCrayfish
 */
public class FurnitureMod implements ModInitializer
{
    public static final Logger LOGGER = LogManager.getLogger(Reference.MOD_ID);

    @Override
    public void onInitialize()
    {
        FurnitureConfig.load();
        ModSounds.init();
        ModBlocks.init();
        ModItems.init();
        ModEntities.init();
        ModBlockEntities.init();
        ModContainers.init();
        ModRecipeTypes.init();
        ModRecipeSerializers.init();
        ModCreativeTabs.init();
        PacketHandler.init();
        CommonHandler.setup();
        ServerTickEvents.START_SERVER_TICK.register(PostOffice::tick);
    }
}
